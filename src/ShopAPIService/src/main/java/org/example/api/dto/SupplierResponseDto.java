package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Информация о поставщике")
public record SupplierResponseDto(

        @Schema(description = "Уникальный идентификатор поставщика", example = "db3c6d40-1beb-4f72-bd82-abc3a49c98fe")
        UUID id,

        @Schema(description = "Название компании-поставщика", example = "ООО Ромашка")
        String name,

        @Schema(description = "UUID адреса поставщика (если привязан)", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID addressId,

        @Schema(description = "Контактный номер телефона", example = "+79991234567")
        String phoneNumber
) {}