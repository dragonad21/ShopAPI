package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Данные для подтверждения сброса пароля по токену из письма")
public record ConfirmResetPasswordRequestDto(

        @Schema(
                description = "Reset-токен, полученный на почту",
                example = "550e8400-e29b-41d4-a716-446655440000",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Reset-токен не может быть пустым")
        String resetCode,

        @Schema(
                description = "Новый пароль (минимум 6 символов)",
                example = "newSecurePassword123",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Новый пароль не может быть пустым")
        String newPassword
) {}