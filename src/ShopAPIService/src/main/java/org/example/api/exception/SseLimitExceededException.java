package org.example.api.exception;

public class SseLimitExceededException extends RuntimeException {
    public SseLimitExceededException(int limit) {
        super("Достигнут лимит SSE-соединений: " + limit);
    }
}