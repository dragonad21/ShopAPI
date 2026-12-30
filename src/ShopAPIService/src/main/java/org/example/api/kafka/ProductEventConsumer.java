package org.example.api.kafka;

import lombok.RequiredArgsConstructor;
import org.example.api.exception.ProductNotFoundException;
import org.example.api.sse.SseService;
import org.example.api.websocket.WebSocketService;
import org.example.datasource.entites.ProductEntity;
import org.example.datasource.repository.ProductRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductEventConsumer {

    private final ProductRepository productRepository;
    private final SseService sseService;
    private final WebSocketService webSocketService;

    @KafkaListener(topics = "product-updates", groupId = "shop-api-group")
    public void handleProductUpdate(ProductUpdateEventDto event) {
        System.out.println("GOT EVENT: " + event);
        try {
            ProductEntity product = productRepository.findById(event.productId())
                    .orElseThrow(() -> new ProductNotFoundException(event.productId()));

            product.setPrice(event.price());
            product.setAvailableStock(event.availableStock());

            productRepository.save(product);

            sseService.sendUpdate("product-update", event);
            webSocketService.sendUpdate(event);

        } catch (Exception e) {
            // Временная обработка надо бы логгер
            System.err.println("Ошибка при обработке события: " + e.getMessage());
        }
    }
}