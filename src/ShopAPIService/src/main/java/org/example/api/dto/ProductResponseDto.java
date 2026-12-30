package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Schema(description = "Информация о товаре")
public record ProductResponseDto(

        @Schema(description = "Уникальный идентификатор товара", example = "db3c6d40-1beb-4f72-bd82-abc3a49c98fe")
        UUID id,

        @Schema(description = "Название товара", example = "Телевизор")
        String name,

        @Schema(description = "Категория товара", example = "Электроника")
        String category,

        @Schema(description = "Цена товара", example = "999.99")
        BigDecimal price,

        @Schema(description = "Доступное количество на складе", example = "10")
        Integer availableStock,

        @Schema(description = "Дата последнего обновления", example = "2026-11-06T14:30:00")
        LocalDateTime lastUpdateDate,

        @Schema(description = "UUID поставщика (если привязан)", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID supplierId,

        @Schema(description = "Список UUID изображений товара", example = "[\"550e8400-e29b-41d4-a716-446655440000\"]")
        List<UUID> imageIds
) {}