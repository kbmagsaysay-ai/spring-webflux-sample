package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Annotation-based REST controller demonstrating:
 * - Flux<T> for collections (list endpoints)
 * - Mono<T> for single items (CRUD endpoints)
 * - @Valid for bean-validation on request bodies
 * - @ResponseStatus for non-200 status codes
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    @GetMapping
    public Flux<Product> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Mono<Product> findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/category/{category}")
    public Flux<Product> findByCategory(@PathVariable String category) {
        return service.findByCategory(category);
    }

    @GetMapping("/summary")
    public Mono<String> summary() {
        return service.getSummary();
    }

    @GetMapping("/expensive")
    public Flux<String> expensive(
            @RequestParam(defaultValue = "100.0") double minPrice,
            @RequestParam(defaultValue = "10") int limit) {
        return service.getExpensiveProductNames(minPrice, limit);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Product> create(@Valid @RequestBody Product product) {
        return service.create(product);
    }

    @PutMapping("/{id}")
    public Mono<Product> update(@PathVariable Long id, @Valid @RequestBody Product product) {
        return service.update(id, product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable Long id) {
        return service.delete(id);
    }
}
