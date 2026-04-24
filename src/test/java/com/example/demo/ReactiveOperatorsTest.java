package com.example.demo;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;

/**
 * Demonstrates core Reactor operators using StepVerifier.
 *
 * StepVerifier subscribes to a publisher and lets you assert:
 * - exact emitted values (expectNext)
 * - number of items (expectNextCount)
 * - completion (verifyComplete)
 * - errors (verifyError / expectError)
 * - virtual time for time-based operators (withVirtualTime)
 */
class ReactiveOperatorsTest {

    // ── Mono basics ──────────────────────────────────────────────────────────

    @Test
    void monoJust() {
        Mono<String> mono = Mono.just("hello");

        StepVerifier.create(mono)
                .expectNext("hello")
                .verifyComplete();
    }

    @Test
    void monoEmpty() {
        Mono<String> mono = Mono.empty();

        StepVerifier.create(mono)
                .verifyComplete(); // emits nothing, then completes
    }

    @Test
    void monoError() {
        Mono<String> mono = Mono.error(new RuntimeException("boom"));

        StepVerifier.create(mono)
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    void monoMap() {
        Mono<Integer> mono = Mono.just("hello")
                .map(String::length); // synchronous transform

        StepVerifier.create(mono)
                .expectNext(5)
                .verifyComplete();
    }

    @Test
    void monoFlatMap() {
        // flatMap: the transform returns another Mono (async operation)
        Mono<String> mono = Mono.just("hello")
                .flatMap(s -> Mono.just(s.toUpperCase()));

        StepVerifier.create(mono)
                .expectNext("HELLO")
                .verifyComplete();
    }

    @Test
    void monoDefaultIfEmpty() {
        Mono<String> mono = Mono.<String>empty()
                .defaultIfEmpty("fallback");

        StepVerifier.create(mono)
                .expectNext("fallback")
                .verifyComplete();
    }

    @Test
    void monoSwitchIfEmpty() {
        Mono<String> mono = Mono.<String>empty()
                .switchIfEmpty(Mono.just("from-switch"));

        StepVerifier.create(mono)
                .expectNext("from-switch")
                .verifyComplete();
    }

    @Test
    void monoOnErrorReturn() {
        Mono<String> mono = Mono.<String>error(new RuntimeException("oops"))
                .onErrorReturn("recovered");

        StepVerifier.create(mono)
                .expectNext("recovered")
                .verifyComplete();
    }

    @Test
    void monoOnErrorResume() {
        Mono<String> mono = Mono.<String>error(new IllegalArgumentException("bad"))
                .onErrorResume(IllegalArgumentException.class, ex -> Mono.just("handled: " + ex.getMessage()));

        StepVerifier.create(mono)
                .expectNext("handled: bad")
                .verifyComplete();
    }

    @Test
    void monoZipWith() {
        Mono<String> first = Mono.just("Hello");
        Mono<String> second = Mono.just("World");

        Mono<String> combined = first.zipWith(second, (a, b) -> a + " " + b);

        StepVerifier.create(combined)
                .expectNext("Hello World")
                .verifyComplete();
    }

    // ── Flux basics ──────────────────────────────────────────────────────────

    @Test
    void fluxJust() {
        Flux<Integer> flux = Flux.just(1, 2, 3);

        StepVerifier.create(flux)
                .expectNext(1, 2, 3)
                .verifyComplete();
    }

    @Test
    void fluxFromIterable() {
        Flux<String> flux = Flux.fromIterable(List.of("a", "b", "c"));

        StepVerifier.create(flux)
                .expectNext("a", "b", "c")
                .verifyComplete();
    }

    @Test
    void fluxRange() {
        Flux<Integer> flux = Flux.range(1, 5);

        StepVerifier.create(flux)
                .expectNext(1, 2, 3, 4, 5)
                .verifyComplete();
    }

    @Test
    void fluxMap() {
        Flux<String> flux = Flux.just(1, 2, 3)
                .map(n -> "item-" + n);

        StepVerifier.create(flux)
                .expectNext("item-1", "item-2", "item-3")
                .verifyComplete();
    }

    @Test
    void fluxFlatMap() {
        // flatMap subscribes to each inner publisher concurrently
        Flux<String> flux = Flux.just("a", "b", "c")
                .flatMap(s -> Flux.just(s.toUpperCase(), s + "!"));

        StepVerifier.create(flux)
                .expectNextCount(6)
                .verifyComplete();
    }

    @Test
    void fluxFilter() {
        Flux<Integer> flux = Flux.range(1, 10)
                .filter(n -> n % 2 == 0);

        StepVerifier.create(flux)
                .expectNext(2, 4, 6, 8, 10)
                .verifyComplete();
    }

    @Test
    void fluxTake() {
        Flux<Integer> flux = Flux.range(1, 100)
                .take(3);

        StepVerifier.create(flux)
                .expectNext(1, 2, 3)
                .verifyComplete();
    }

    @Test
    void fluxSkip() {
        Flux<Integer> flux = Flux.range(1, 5)
                .skip(2);

        StepVerifier.create(flux)
                .expectNext(3, 4, 5)
                .verifyComplete();
    }

    @Test
    void fluxCollectList() {
        Mono<List<Integer>> mono = Flux.range(1, 4)
                .collectList();

        StepVerifier.create(mono)
                .expectNext(List.of(1, 2, 3, 4))
                .verifyComplete();
    }

    @Test
    void fluxConcat() {
        // concat: subscribes to publishers sequentially, preserves order
        Flux<Integer> flux = Flux.concat(
                Flux.just(1, 2),
                Flux.just(3, 4)
        );

        StepVerifier.create(flux)
                .expectNext(1, 2, 3, 4)
                .verifyComplete();
    }

    @Test
    void fluxMerge() {
        // merge: subscribes to all publishers eagerly, order may interleave
        Flux<String> a = Flux.just("a1", "a2");
        Flux<String> b = Flux.just("b1", "b2");

        StepVerifier.create(Flux.merge(a, b))
                .expectNextCount(4)
                .verifyComplete();
    }

    @Test
    void fluxZip() {
        Flux<String> names = Flux.just("Alice", "Bob");
        Flux<Integer> ages = Flux.just(30, 25);

        Flux<String> zipped = Flux.zip(names, ages, (name, age) -> name + " is " + age);

        StepVerifier.create(zipped)
                .expectNext("Alice is 30", "Bob is 25")
                .verifyComplete();
    }

    @Test
    void fluxDistinct() {
        Flux<Integer> flux = Flux.just(1, 2, 2, 3, 1, 4)
                .distinct();

        StepVerifier.create(flux)
                .expectNext(1, 2, 3, 4)
                .verifyComplete();
    }

    @Test
    void fluxOnErrorReturn() {
        Flux<Integer> flux = Flux.just(1, 2, 0, 3)
                .map(n -> 10 / n)
                .onErrorReturn(-1);

        StepVerifier.create(flux)
                .expectNext(10, 5, -1)
                .verifyComplete();
    }

    @Test
    void fluxOnErrorResume() {
        Flux<String> flux = Flux.<String>error(new RuntimeException("fail"))
                .onErrorResume(ex -> Flux.just("fallback-1", "fallback-2"));

        StepVerifier.create(flux)
                .expectNext("fallback-1", "fallback-2")
                .verifyComplete();
    }

    // ── Time-based operators with virtual time ────────────────────────────────

    @Test
    void fluxIntervalWithVirtualTime() {
        // Virtual time advances the clock without real waiting
        StepVerifier.withVirtualTime(() -> Flux.interval(Duration.ofSeconds(1)).take(3))
                .expectSubscription()
                .thenAwait(Duration.ofSeconds(3))
                .expectNext(0L, 1L, 2L)
                .verifyComplete();
    }

    @Test
    void monoDelayWithVirtualTime() {
        StepVerifier.withVirtualTime(() -> Mono.just("delayed").delayElement(Duration.ofSeconds(5)))
                .expectSubscription()
                .thenAwait(Duration.ofSeconds(5))
                .expectNext("delayed")
                .verifyComplete();
    }

    // ── Combining operators ───────────────────────────────────────────────────

    @Test
    void fluxSwitchIfEmpty() {
        Flux<String> flux = Flux.<String>empty()
                .switchIfEmpty(Flux.just("default-1", "default-2"));

        StepVerifier.create(flux)
                .expectNext("default-1", "default-2")
                .verifyComplete();
    }

    @Test
    void monoFromSupplier() {
        // Mono.fromSupplier is lazy — the supplier runs only when subscribed
        Mono<String> mono = Mono.fromSupplier(() -> "computed");

        StepVerifier.create(mono)
                .expectNext("computed")
                .verifyComplete();
    }

    @Test
    void monoDefer() {
        // Mono.defer creates a new publisher per subscription — useful for fresh state
        Mono<Long> mono = Mono.defer(() -> Mono.just(System.currentTimeMillis()));

        StepVerifier.create(mono)
                .expectNextCount(1)
                .verifyComplete();
    }
}
