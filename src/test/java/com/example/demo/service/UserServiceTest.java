package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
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
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserService service;

    private User alice;

    @BeforeEach
    void setUp() {
        alice = User.builder().id(1L).username("alice").email("alice@example.com").build();
    }

    @Test
    void findAll_returnsAllUsers() {
        when(repository.findAll()).thenReturn(Flux.just(alice));

        StepVerifier.create(service.findAll())
                .expectNext(alice)
                .verifyComplete();
    }

    @Test
    void findById_existingId_returnsUser() {
        when(repository.findById(1L)).thenReturn(Mono.just(alice));

        StepVerifier.create(service.findById(1L))
                .expectNext(alice)
                .verifyComplete();
    }

    @Test
    void findById_missingId_emitsNotFoundException() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(service.findById(99L))
                .expectError(NotFoundException.class)
                .verify();
    }

    @Test
    void create_newUsername_savesUser() {
        when(repository.existsByUsername("alice")).thenReturn(Mono.just(false));
        when(repository.save(any())).thenReturn(Mono.just(alice));

        StepVerifier.create(service.create(alice))
                .expectNext(alice)
                .verifyComplete();
    }

    @Test
    void create_duplicateUsername_emitsIllegalArgumentException() {
        when(repository.existsByUsername("alice")).thenReturn(Mono.just(true));

        StepVerifier.create(service.create(alice))
                .expectErrorMatches(ex ->
                        ex instanceof IllegalArgumentException &&
                        ex.getMessage().contains("alice"))
                .verify();
    }

    @Test
    void update_existingId_updatesUser() {
        User updated = User.builder().username("alice2").email("alice2@example.com").build();
        when(repository.findById(1L)).thenReturn(Mono.just(alice));
        when(repository.save(any())).thenReturn(Mono.just(
                User.builder().id(1L).username("alice2").email("alice2@example.com").build()));

        StepVerifier.create(service.update(1L, updated))
                .expectNextMatches(u -> "alice2".equals(u.getUsername()))
                .verifyComplete();
    }

    @Test
    void delete_existingId_deletesSuccessfully() {
        when(repository.findById(1L)).thenReturn(Mono.just(alice));
        when(repository.deleteById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(service.delete(1L))
                .verifyComplete();
    }

    @Test
    void delete_missingId_emitsNotFoundException() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(service.delete(99L))
                .expectError(NotFoundException.class)
                .verify();
    }
}
