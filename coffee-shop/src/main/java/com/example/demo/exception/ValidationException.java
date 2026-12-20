package com.example.demo.exception;

/**
 * Thrown when input data breaks a business rule (empty name, negative price, wrong status...).
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
