package org.example.api.sse;

import jakarta.annotation.PreDestroy;
import org.example.api.exception.SseLimitExceededException;
import org.example.api.kafka.ProductUpdateEventDto;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class SseService {

    private static final int MAX_SSE_SESSIONS = 10000;
    private static final long TIMEOUT = 30 * 60 * 1000L; // 30 минут
    private static final long PING_INTERVAL = 30 * 1000L; // 30 секунд

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public SseService() {
        scheduler.scheduleAtFixedRate(this::sendPing, PING_INTERVAL, PING_INTERVAL, TimeUnit.MILLISECONDS);
    }

    public SseEmitter subscribe() {
        if (emitters.size() >= MAX_SSE_SESSIONS) {
            throw new SseLimitExceededException(MAX_SSE_SESSIONS);
        }

        SseEmitter emitter = new SseEmitter(TIMEOUT);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));
        emitters.add(emitter);
        return emitter;
    }

    // Рассылка события всем подключенным клиентам
    public void sendUpdate(String eventName, ProductUpdateEventDto data) {
        for (SseEmitter emitter : emitters) {
            synchronized (emitter){
                try {
                    emitter.send(SseEmitter.event()
                            .name(eventName)
                            .data(data, MediaType.APPLICATION_JSON));
                } catch (IOException e) {
                    emitters.remove(emitter);
                    System.err.println("Ошибка отправки SSE, клиент удален: " + e.getMessage());
                }
            }
        }
    }

    // Пинг всем клиентам
    private void sendPing() {
        for (SseEmitter emitter : emitters) {
            synchronized (emitter){
                try {
                    emitter.send(SseEmitter.event()
                            .name("ping"));
                } catch (IOException e) {
                    emitters.remove(emitter);
                }
            }
        }
    }

    // Вызывается Spring при остановке приложения
    @PreDestroy
    public void shutdown() {
        scheduler.shutdown(); // Останавливаем планировщик, чтобы не было утечек потоков
    }
}