package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Данные для частичного обновления клиента (PATCH)")
public record ClientPatchDto(

        @Size(max = 100, message = "Имя не должно превышать 100 символов")
        @Schema(description = "Имя клиента", example = "Иван")
        String name,

        @Size(max = 100, message = "Фамилия не должна превышать 100 символов")
        @Schema(description = "Фамилия клиента", example = "Иванов")
        String surname,

        @Past(message = "Дата рождения должна быть в прошлом")
        @Schema(description = "Дата рождения клиента в формате ISO", example = "1990-01-01")
        LocalDate birthday,

        @Schema(description = "Пол клиента: M (мужской) или F (женский)", example = "M", allowableValues = {"M", "F"})
        String gender,

        @Schema(description = "UUID существующего адреса", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID addressId
) {}