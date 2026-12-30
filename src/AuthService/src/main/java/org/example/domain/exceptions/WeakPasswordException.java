package org.example.domain.exceptions;

public class WeakPasswordException extends RuntimeException {
    public WeakPasswordException() {
        super("Password must be at least 6 characters");
    }
}