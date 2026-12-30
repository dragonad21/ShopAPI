package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запрос на уменьшение количества товара")
public record StockDecreaseDto(

        @NotNull(message = "Количество для уменьшения обязательно")
        @Min(value = 1, message = "Количество для уменьшения должно быть больше 0")
        @Schema(description = "На сколько уменьшить остаток", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer amount
) {}