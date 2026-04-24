package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    public Flux<User> findAll() {
        return repository.findAll();
    }

    public Mono<User> findById(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(NotFoundException.forUser(id)));
    }

    public Mono<User> create(User user) {
        return repository.existsByUsername(user.getUsername())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new IllegalArgumentException(
                                "Username already taken: " + user.getUsername()));
                    }
                    return repository.save(user);
                });
    }

    public Mono<User> update(Long id, User updated) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(NotFoundException.forUser(id)))
                .map(existing -> {
                    existing.setUsername(updated.getUsername());
                    existing.setEmail(updated.getEmail());
                    return existing;
                })
                .flatMap(repository::save);
    }

    public Mono<Void> delete(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(NotFoundException.forUser(id)))
                .flatMap(u -> repository.deleteById(id));
    }
}
