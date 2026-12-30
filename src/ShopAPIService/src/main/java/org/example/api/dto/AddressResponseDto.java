package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Информация об адресе")
public record AddressResponseDto(

        @Schema(description = "Уникальный идентификатор адреса", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID id,

        @Schema(description = "Двухбуквенный код страны", example = "RU")
        String country,

        @Schema(description = "Название города", example = "Москва")
        String city,

        @Schema(description = "Улица и номер дома", example = "Ленина 42")
        String street
) {}