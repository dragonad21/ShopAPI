package org.example.api.exception;

import java.util.UUID;

public class AddressNotFoundException extends RuntimeException {
    public AddressNotFoundException(UUID id) {
        super("Адрес с ID " + id + " не найден");
    }
}