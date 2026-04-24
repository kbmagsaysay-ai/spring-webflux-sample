package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class UserRepository {

    private final Map<Long, User> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public Mono<User> save(User user) {
        if (user.getId() == null) {
            user.setId(idSequence.getAndIncrement());
        }
        store.put(user.getId(), user);
        return Mono.just(user);
    }

    public Mono<User> findById(Long id) {
        return Mono.justOrEmpty(store.get(id));
    }

    public Flux<User> findAll() {
        return Flux.fromIterable(store.values());
    }

    public Mono<Boolean> existsByUsername(String username) {
        return Flux.fromIterable(store.values())
                .any(u -> username.equalsIgnoreCase(u.getUsername()));
    }

    public Mono<Void> deleteById(Long id) {
        store.remove(id);
        return Mono.empty();
    }

    public void clear() {
        store.clear();
        idSequence.set(1);
    }
}
