package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Пара JWT-токенов, возвращаемая после успешной аутентификации")
public record JwtResponseDto(

        @Schema(
                description = "Access-токен (короткоживущий, для доступа к API)",
                example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI1NTBlODQwMC1lMjliLTQxZDQtYTcxNi00NDY2NTU0NDAwMDAifQ.abc123",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String accessToken,

        @Schema(
                description = "Refresh-токен (долгоживущий, для обновления access-токена)",
                example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI1NTBlODQwMC1lMjliLTQxZDQtYTcxNi00NDY2NTU0NDAwMDAifQ.def456",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String refreshToken
) {}