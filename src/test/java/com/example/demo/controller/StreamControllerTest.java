package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@WebFluxTest(StreamController.class)
class StreamControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ProductService productService;

    private static final Product LAPTOP =
            Product.builder().id(1L).name("Laptop").price(999.99).category("Electronics").build();

    @Test
    void streamProducts_emitsProductEvents() {
        when(productService.findAll()).thenReturn(Flux.just(LAPTOP));

        webTestClient.get().uri("/api/stream/products")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .returnResult(Product.class)
                .getResponseBody()
                .as(StepVerifier::create)
                .expectNextMatches(p -> "Laptop".equals(p.getName()))
                .verifyComplete();
    }

    @Test
    void heartbeat_emitsAtLeastOneEvent() {
        // Decode as raw String to avoid JSON-parsing the plain-text SSE data field
        Flux<String> rawLines = webTestClient
                .get().uri("/api/stream/heartbeat")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .returnResult(String.class)
                .getResponseBody()
                .take(1);

        StepVerifier.create(rawLines)
                .expectNextCount(1)
                .thenCancel()
                .verify();
    }

    @Test
    void ticker_emitsMergedEvents() {
        when(productService.findAll()).thenReturn(Flux.just(LAPTOP));

        webTestClient.get().uri("/api/stream/ticker")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .returnResult(String.class)
                .getResponseBody()
                .as(body -> StepVerifier.create(body.take(1)))
                .expectNextCount(1)
                .verifyComplete();
    }
}
