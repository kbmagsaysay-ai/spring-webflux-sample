package com.example.demo.handler;

import com.example.demo.config.RouterConfig;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.User;
import com.example.demo.service.ProductService;
import com.example.demo.service.UserService;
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
 * Tests for the functional router — needs both RouterConfig and UserHandler imported.
 * ProductService is mocked to satisfy ProductController which is loaded by @WebFluxTest.
 */
@WebFluxTest
@Import({RouterConfig.class, UserHandler.class})
class UserHandlerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private UserService userService;

    @MockBean
    private ProductService productService;

    private static final User ALICE =
            User.builder().id(1L).username("alice").email("alice@example.com").build();

    @Test
    void findAll_returnsUserList() {
        when(userService.findAll()).thenReturn(Flux.just(ALICE));

        webTestClient.get().uri("/api/users")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(User.class)
                .hasSize(1);
    }

    @Test
    void findById_existingId_returnsUser() {
        when(userService.findById(1L)).thenReturn(Mono.just(ALICE));

        webTestClient.get().uri("/api/users/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(User.class)
                .isEqualTo(ALICE);
    }

    @Test
    void findById_missingId_returns404() {
        when(userService.findById(99L))
                .thenReturn(Mono.error(NotFoundException.forUser(99L)));

        webTestClient.get().uri("/api/users/99")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void create_validUser_returns201() {
        when(userService.create(any())).thenReturn(Mono.just(ALICE));

        webTestClient.post().uri("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(ALICE)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(User.class)
                .isEqualTo(ALICE);
    }

    @Test
    void create_duplicateUsername_returns400() {
        when(userService.create(any()))
                .thenReturn(Mono.error(new IllegalArgumentException("Username already taken: alice")));

        webTestClient.post().uri("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(ALICE)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void update_existingId_returnsUpdatedUser() {
        when(userService.update(eq(1L), any())).thenReturn(Mono.just(ALICE));

        webTestClient.put().uri("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(ALICE)
                .exchange()
                .expectStatus().isOk()
                .expectBody(User.class)
                .isEqualTo(ALICE);
    }

    @Test
    void update_missingId_returns404() {
        when(userService.update(eq(99L), any()))
                .thenReturn(Mono.error(NotFoundException.forUser(99L)));

        webTestClient.put().uri("/api/users/99")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(ALICE)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void delete_existingId_returns204() {
        when(userService.delete(1L)).thenReturn(Mono.empty());

        webTestClient.delete().uri("/api/users/1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void delete_missingId_returns404() {
        when(userService.delete(99L))
                .thenReturn(Mono.error(NotFoundException.forUser(99L)));

        webTestClient.delete().uri("/api/users/99")
                .exchange()
                .expectStatus().isNotFound();
    }
}
