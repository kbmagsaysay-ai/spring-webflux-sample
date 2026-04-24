package com.example.demo.repository;

import com.example.demo.model.Product;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory reactive repository demonstrating Mono and Flux as return types.
 * A real application would use R2DBC or another reactive data source.
 */
@Repository
public class ProductRepository {

    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public Mono<Product> save(Product product) {
        if (product.getId() == null) {
            product.setId(idSequence.getAndIncrement());
        }
        store.put(product.getId(), product);
        return Mono.just(product);
    }

    public Mono<Product> findById(Long id) {
        // Mono.justOrEmpty emits empty if value is null — avoids NullPointerException
        return Mono.justOrEmpty(store.get(id));
    }

    public Flux<Product> findAll() {
        return Flux.fromIterable(store.values());
    }

    public Flux<Product> findByCategory(String category) {
        return Flux.fromIterable(store.values())
                .filter(p -> category.equalsIgnoreCase(p.getCategory()));
    }

    public Mono<Boolean> existsById(Long id) {
        return Mono.just(store.containsKey(id));
    }

    public Mono<Void> deleteById(Long id) {
        store.remove(id);
        return Mono.empty();
    }

    public Mono<Long> count() {
        return Mono.just((long) store.size());
    }

    public void clear() {
        store.clear();
        idSequence.set(1);
    }
}
