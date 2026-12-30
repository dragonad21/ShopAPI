package org.example.api.exception;

import java.util.UUID;

public class SupplierNotFoundException extends RuntimeException {
    public SupplierNotFoundException(UUID id) {
        super("Поставщик с ID " + id + " не найден");
    }
}