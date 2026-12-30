package org.example.api.exception;

import java.util.UUID;

public class ClientNotFoundException extends RuntimeException {
    public ClientNotFoundException(UUID id) {
        super("Клиент с ID " + id + " не найден");
    }
}