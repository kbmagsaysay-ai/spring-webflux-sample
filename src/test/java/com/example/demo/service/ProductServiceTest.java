package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private Product laptop;
    private Product phone;

    @BeforeEach
    void setUp() {
        laptop = Product.builder().id(1L).name("Laptop").price(999.99).category("Electronics").build();
        phone  = Product.builder().id(2L).name("Phone").price(499.99).category("Electronics").build();
    }

    @Test
    void findAll_returnsAllProducts() {
        when(repository.findAll()).thenReturn(Flux.just(laptop, phone));

        StepVerifier.create(service.findAll())
                .expectNext(laptop, phone)
                .verifyComplete();
    }

    @Test
    void findById_existingId_returnsProduct() {
        when(repository.findById(1L)).thenReturn(Mono.just(laptop));

        StepVerifier.create(service.findById(1L))
                .expectNext(laptop)
                .verifyComplete();
    }

    @Test
    void findById_missingId_emitsNotFoundException() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(service.findById(99L))
                .expectErrorMatches(ex ->
                        ex instanceof NotFoundException &&
                        ex.getMessage().contains("99"))
                .verify();
    }

    @Test
    void create_savesAndReturnsProduct() {
        Product newProduct = Product.builder().name("Tablet").price(299.0).category("Electronics").build();
        Product saved = Product.builder().id(3L).name("Tablet").price(299.0).category("Electronics").build();
        when(repository.save(newProduct)).thenReturn(Mono.just(saved));

        StepVerifier.create(service.create(newProduct))
                .expectNext(saved)
                .verifyComplete();
    }

    @Test
    void update_existingId_updatesAndReturns() {
        Product updated = Product.builder().name("Laptop Pro").price(1299.0).category("Electronics").build();
        when(repository.findById(1L)).thenReturn(Mono.just(laptop));
        when(repository.save(any())).thenReturn(Mono.just(
                Product.builder().id(1L).name("Laptop Pro").price(1299.0).category("Electronics").build()));

        StepVerifier.create(service.update(1L, updated))
                .expectNextMatches(p -> "Laptop Pro".equals(p.getName()) && p.getPrice() == 1299.0)
                .verifyComplete();
    }

    @Test
    void update_missingId_emitsNotFoundException() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(service.update(99L, laptop))
                .expectError(NotFoundException.class)
                .verify();
    }

    @Test
    void delete_existingId_deletesSuccessfully() {
        when(repository.existsById(1L)).thenReturn(Mono.just(true));
        when(repository.deleteById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(service.delete(1L))
                .verifyComplete();
    }

    @Test
    void delete_missingId_emitsNotFoundException() {
        when(repository.existsById(99L)).thenReturn(Mono.just(false));

        StepVerifier.create(service.delete(99L))
                .expectError(NotFoundException.class)
                .verify();
    }

    @Test
    void getSummary_returnsCombinedString() {
        when(repository.count()).thenReturn(Mono.just(2L));

        StepVerifier.create(service.getSummary())
                .expectNext("Total products: 2")
                .verifyComplete();
    }

    @Test
    void getExpensiveProductNames_filtersAndMaps() {
        when(repository.findAll()).thenReturn(Flux.just(laptop, phone));

        StepVerifier.create(service.getExpensiveProductNames(600.0, 10))
                .expectNext("Laptop")
                .verifyComplete();
    }

    @Test
    void findAllSafe_onError_returnsEmptyFlux() {
        when(repository.findAll()).thenReturn(Flux.error(new RuntimeException("DB down")));

        StepVerifier.create(service.findAllSafe())
                .verifyComplete(); // empty flux, no error propagated
    }
}
