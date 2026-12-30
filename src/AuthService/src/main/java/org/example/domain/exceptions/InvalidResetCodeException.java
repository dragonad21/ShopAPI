package org.example.domain.exceptions;

public class InvalidResetCodeException extends RuntimeException {
    public InvalidResetCodeException() {
        super("Invalid or expired reset code");
    }
}