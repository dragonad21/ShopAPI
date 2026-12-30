package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Информация об изображении")
public record ImageResponseDto(
        @Schema(description = "Уникальный идентификатор изображения", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID id,

        @Schema(description = "ID товара, к которому привязано изображение", example = "db3c6d40-1beb-4f72-bd82-abc3a49c98fe")
        UUID productId,

        @Schema(description = "Бинарные данные изображения")
        byte[] imageData
) {}