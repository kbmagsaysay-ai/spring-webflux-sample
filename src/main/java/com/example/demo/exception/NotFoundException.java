package com.example.demo.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException forProduct(Long id) {
        return new NotFoundException("Product not found with id: " + id);
    }

    public static NotFoundException forUser(Long id) {
        return new NotFoundException("User not found with id: " + id);
    }
}
