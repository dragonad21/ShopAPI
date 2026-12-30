package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "Данные для создания поставщика")
public record SupplierRequestDto(

        @NotBlank(message = "Название поставщика не может быть пустым")
        @Size(max = 100, message = "Название не должно превышать 100 символов")
        @Schema(description = "Название компании-поставщика", example = "ООО Ромашка", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @Schema(description = "UUID существующего адреса", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID addressId,

        @Size(max = 20, message = "Номер телефона не должен превышать 20 символов")
        @Schema(description = "Контактный номер телефона", example = "+79991234567")
        String phoneNumber
) {}