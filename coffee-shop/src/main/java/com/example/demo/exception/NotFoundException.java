package com.example.demo.exception;

/**
 * Thrown when a record (category, item, order, employee) does not exist.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
