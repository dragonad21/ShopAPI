package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Запрос на вход через Google")
public record GoogleAuthRequestDto(
        @Schema(description = "Google ID Token, полученный на клиенте", example = "eyJhbGciOiJSUzI1NiIsImtpZCI6...")
        String idToken
) {}