package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Demonstrates common reactive operators:
 *   map        – synchronous 1-to-1 transform
 *   flatMap    – async 1-to-1 (returns Mono/Flux inside)
 *   filter     – predicate-based filtering on Flux
 *   switchIfEmpty – fallback when upstream is empty
 *   zipWith    – combine two Monos into a tuple
 *   onErrorResume – recover from errors with a fallback
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;

    public Flux<Product> findAll() {
        return repository.findAll();
    }

    public Mono<Product> findById(Long id) {
        return repository.findById(id)
                // switchIfEmpty: emit error when the upstream Mono completes empty
                .switchIfEmpty(Mono.error(NotFoundException.forProduct(id)));
    }

    public Flux<Product> findByCategory(String category) {
        return repository.findByCategory(category);
    }

    /**
     * Demonstrates flatMap: each save is an async operation chained reactively.
     */
    public Mono<Product> create(Product product) {
        return repository.save(product);
    }

    /**
     * Demonstrates flatMap chaining: first find, then mutate, then save.
     */
    public Mono<Product> update(Long id, Product updated) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(NotFoundException.forProduct(id)))
                // map: synchronous transform on the found entity
                .map(existing -> {
                    existing.setName(updated.getName());
                    existing.setPrice(updated.getPrice());
                    existing.setCategory(updated.getCategory());
                    return existing;
                })
                // flatMap: the next step is async (returns Mono<Product>)
                .flatMap(repository::save);
    }

    public Mono<Void> delete(Long id) {
        return repository.existsById(id)
                .filter(Boolean::booleanValue)
                .switchIfEmpty(Mono.error(NotFoundException.forProduct(id)))
                .flatMap(exists -> repository.deleteById(id));
    }

    /**
     * Demonstrates zipWith: combine product count with a label Mono.
     */
    public Mono<String> getSummary() {
        Mono<Long> count = repository.count();
        Mono<String> label = Mono.just("Total products");
        return count.zipWith(label, (c, l) -> l + ": " + c);
    }

    /**
     * Demonstrates Flux operators: filter, map, take.
     */
    public Flux<String> getExpensiveProductNames(double minPrice, int limit) {
        return repository.findAll()
                .filter(p -> p.getPrice() >= minPrice)
                .map(Product::getName)
                .take(limit);
    }

    /**
     * Demonstrates onErrorResume: return empty Flux on any repository failure.
     */
    public Flux<Product> findAllSafe() {
        return repository.findAll()
                .onErrorResume(ex -> Flux.empty());
    }
}
