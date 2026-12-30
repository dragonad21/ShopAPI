package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.example.domain.enums.Gender;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Данные клиента в ответе API")
public record ClientResponseDto(

        @Schema(description = "UUID клиента", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID id,

        @Schema(description = "Имя", example = "Иван")
        String name,

        @Schema(description = "Фамилия", example = "Иванов")
        String surname,

        @Schema(description = "Дата рождения", example = "1990-01-01")
        LocalDate birthday,

        @Schema(description = "Пол: M или F", example = "M")
        Gender gender,

        @Schema(description = "Дата и время регистрации", example = "2026-11-06T14:30:00")
        LocalDateTime registrationDate,

        @Schema(description = "UUID адреса клиента (если адрес привязан)", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID addressId
) {}