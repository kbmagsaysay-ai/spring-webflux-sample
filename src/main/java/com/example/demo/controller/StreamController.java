package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;

/**
 * Demonstrates Server-Sent Events (SSE) streaming with Spring WebFlux.
 *
 * SSE is a one-way, long-lived HTTP connection where the server pushes events
 * to clients using the text/event-stream media type. Flux is the natural fit
 * because it models an asynchronous sequence of zero or more items.
 */
@RestController
@RequestMapping("/api/stream")
@RequiredArgsConstructor
public class StreamController {

    private final ProductService productService;

    /**
     * Streams all products as SSE events — each product becomes one event.
     * The connection closes after the last product is emitted.
     */
    @GetMapping(value = "/products", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Product>> streamProducts() {
        return productService.findAll()
                .map(product -> ServerSentEvent.<Product>builder()
                        .id(String.valueOf(product.getId()))
                        .event("product")
                        .data(product)
                        .build());
    }

    /**
     * Emits a heartbeat event every second with the current server timestamp.
     * The Flux never completes — the client disconnects to stop the stream.
     *
     * Demonstrates:
     * - Flux.interval for periodic emission
     * - delayElements / interval as a backpressure-friendly tick source
     */
    @GetMapping(value = "/heartbeat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> heartbeat() {
        return Flux.interval(Duration.ofSeconds(1))
                .map(tick -> ServerSentEvent.<String>builder()
                        .id(String.valueOf(tick))
                        .event("heartbeat")
                        .data("server-time=" + Instant.now())
                        .build());
    }

    /**
     * Combines a finite product stream with periodic counter ticks,
     * demonstrating Flux.merge to interleave two independent publishers.
     */
    @GetMapping(value = "/ticker", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> ticker() {
        Flux<ServerSentEvent<String>> productNames = productService.findAll()
                .map(p -> ServerSentEvent.<String>builder()
                        .event("product-name")
                        .data(p.getName())
                        .build());

        Flux<ServerSentEvent<String>> ticks = Flux.interval(Duration.ofMillis(500))
                .take(5)
                .map(i -> ServerSentEvent.<String>builder()
                        .event("tick")
                        .data("tick-" + i)
                        .build());

        return Flux.merge(productNames, ticks);
    }
}
