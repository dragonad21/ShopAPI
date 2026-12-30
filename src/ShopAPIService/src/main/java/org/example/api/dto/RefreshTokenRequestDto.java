package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Запрос на обновление access-токена")
public record RefreshTokenRequestDto(
        @Schema(description = "Refresh-токен", example = "eyJhbGciOiJIUzI1NiJ9...",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Refresh-токен не может быть пустым")
        String refreshToken
) {}