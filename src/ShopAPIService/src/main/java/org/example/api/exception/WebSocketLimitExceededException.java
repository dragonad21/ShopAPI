package org.example.api.exception;

public class WebSocketLimitExceededException extends RuntimeException {
    public WebSocketLimitExceededException(int limit) {
        super("Достигнут лимит WebSocket-соединений: " + limit);
    }
}