package com.example.demo.controller;

import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Product;
import com.example.demo.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * WebFlux slice test: only the web layer is loaded.
 * Services are mocked with @MockBean.
 * WebTestClient is injected automatically for HTTP assertions.
 */
@WebFluxTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ProductService productService;

    private static final Product LAPTOP =
            Product.builder().id(1L).name("Laptop").price(999.99).category("Electronics").build();

    private static final Product PHONE =
            Product.builder().id(2L).name("Phone").price(499.99).category("Electronics").build();

    @Test
    void findAll_returnsProductList() {
        when(productService.findAll()).thenReturn(Flux.just(LAPTOP, PHONE));

        webTestClient.get().uri("/api/products")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Product.class)
                .hasSize(2);
    }

    @Test
    void findById_existingId_returnsProduct() {
        when(productService.findById(1L)).thenReturn(Mono.just(LAPTOP));

        webTestClient.get().uri("/api/products/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Product.class)
                .isEqualTo(LAPTOP);
    }

    @Test
    void findById_missingId_returns404() {
        when(productService.findById(99L))
                .thenReturn(Mono.error(NotFoundException.forProduct(99L)));

        webTestClient.get().uri("/api/products/99")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void findByCategory_returnsFilteredProducts() {
        when(productService.findByCategory("Electronics")).thenReturn(Flux.just(LAPTOP, PHONE));

        webTestClient.get().uri("/api/products/category/Electronics")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Product.class)
                .hasSize(2);
    }

    @Test
    void getSummary_returnsString() {
        when(productService.getSummary()).thenReturn(Mono.just("Total products: 2"));

        webTestClient.get().uri("/api/products/summary")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo("Total products: 2");
    }

    @Test
    void getExpensive_returnsNames() {
        when(productService.getExpensiveProductNames(100.0, 10)).thenReturn(Flux.just("Laptop"));

        webTestClient.get().uri("/api/products/expensive")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(String.class)
                .hasSize(1)
                .contains("Laptop");
    }

    @Test
    void create_validBody_returns201() {
        when(productService.create(any())).thenReturn(Mono.just(LAPTOP));

        webTestClient.post().uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(LAPTOP)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(Product.class)
                .isEqualTo(LAPTOP);
    }

    @Test
    void create_invalidBody_returns400() {
        Product invalid = Product.builder().name("").price(-1.0).category("").build();

        webTestClient.post().uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalid)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void update_existingId_returnsUpdatedProduct() {
        when(productService.update(eq(1L), any())).thenReturn(Mono.just(LAPTOP));

        webTestClient.put().uri("/api/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(LAPTOP)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Product.class)
                .isEqualTo(LAPTOP);
    }

    @Test
    void update_missingId_returns404() {
        when(productService.update(eq(99L), any()))
                .thenReturn(Mono.error(NotFoundException.forProduct(99L)));

        webTestClient.put().uri("/api/products/99")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(LAPTOP)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void delete_existingId_returns204() {
        when(productService.delete(1L)).thenReturn(Mono.empty());

        webTestClient.delete().uri("/api/products/1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void delete_missingId_returns404() {
        when(productService.delete(99L))
                .thenReturn(Mono.error(NotFoundException.forProduct(99L)));

        webTestClient.delete().uri("/api/products/99")
                .exchange()
                .expectStatus().isNotFound();
    }
}
