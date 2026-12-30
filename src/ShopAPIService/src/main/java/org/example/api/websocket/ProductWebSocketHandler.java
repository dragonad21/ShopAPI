package org.example.api.websocket;

import lombok.RequiredArgsConstructor;
import org.example.api.exception.WebSocketLimitExceededException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
@RequiredArgsConstructor
public class ProductWebSocketHandler extends TextWebSocketHandler {

    private final WebSocketService webSocketService;

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        try {
            webSocketService.register(session);
        } catch (WebSocketLimitExceededException e) {
            try {
                session.close(CloseStatus.SERVICE_OVERLOAD);
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        webSocketService.unregister(session);
    }

    @Override
    public void handleTransportError(@NonNull WebSocketSession session, @NonNull Throwable exception) {
        webSocketService.unregister(session);
    }
}