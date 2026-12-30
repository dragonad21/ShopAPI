package org.example.domain.exceptions;

import java.util.UUID;

public class UserNotFoundByIdException extends RuntimeException {
    public UserNotFoundByIdException(UUID id) {
        super("User not found by id: " + id);
    }
}