package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Schema(description = "Данные для создания товара")
public record ProductRequestDto(

        @NotBlank(message = "Название не может быть пустым")
        @Size(max = 100, message = "Название не должно превышать 100 символов")
        @Schema(description = "Название товара", example = "Телевизор", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @NotBlank(message = "Категория не может быть пустой")
        @Size(max = 100, message = "Категория не должна превышать 100 символов")
        @Schema(description = "Категория товара", example = "Электроника", requiredMode = Schema.RequiredMode.REQUIRED)
        String category,

        @NotNull(message = "Цена обязательна")
        @DecimalMin(value = "0.0", inclusive = true, message = "Цена не может быть отрицательной")
        @Schema(description = "Цена товара", example = "999.99", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal price,

        @NotNull(message = "Количество обязательно")
        @Min(value = 0, message = "Количество не может быть отрицательным")
        @Schema(description = "Доступное количество на складе", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer availableStock,

        @Schema(description = "ID поставщика", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID supplierId,

        @Schema(description = "ID изображений", example = "[\"550e8400-e29b-41d4-a716-446655440000\"]")
        List<UUID> imageIds
) {}