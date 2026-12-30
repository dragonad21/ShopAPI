package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Данные для смены пароля авторизованным пользователем")
public record ChangePasswordRequestDto(

        @Schema(
                description = "Текущий (старый) пароль",
                example = "oldPassword123",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Старый пароль не может быть пустым")
        String oldPassword,

        @Schema(
                description = "Новый пароль (минимум 6 символов)",
                example = "newPassword123",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Новый пароль не может быть пустым")
        @Size(min = 6, message = "Пароль должен быть не короче 6 символов")
        String newPassword
) {}