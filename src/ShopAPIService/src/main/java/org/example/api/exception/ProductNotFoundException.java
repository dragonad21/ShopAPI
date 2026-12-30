package org.example.api.exception;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(UUID id) {
        super("Товар с ID " + id + " не найден");
    }
}