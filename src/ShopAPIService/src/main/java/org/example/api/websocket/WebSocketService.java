package org.example.api.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.api.exception.WebSocketLimitExceededException;
import org.example.api.kafka.ProductUpdateEventDto;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WebSocketService {

    private static final int MAX_SESSIONS = 10000;

    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final ObjectMapper objectMapper;

    public WebSocketService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void register(WebSocketSession session) {
        if (sessions.size() >= MAX_SESSIONS) {
            throw new WebSocketLimitExceededException(MAX_SESSIONS);
        }
        sessions.add(session);
    }

    public void unregister(WebSocketSession session) {
        sessions.remove(session);
    }

    public void sendUpdate(ProductUpdateEventDto data) {
        String payload;
        try {
            payload = objectMapper.writeValueAsString(data);
        } catch (IOException e) {
            return;
        }

        TextMessage message = new TextMessage(payload);

        for (WebSocketSession session : sessions) {
            if (!session.isOpen()) {
                sessions.remove(session);
                continue;
            }
            synchronized (session) {
                try {
                    session.sendMessage(message);
                } catch (IOException e) {
                    sessions.remove(session);
                }
            }
        }
    }
}