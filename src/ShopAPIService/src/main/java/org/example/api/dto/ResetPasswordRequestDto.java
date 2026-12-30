package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Запрос на сброс пароля")
public record ResetPasswordRequestDto(
        @NotBlank(message = "Email не может быть пустым")
        @Email(message = "Некорректный формат email")
        @Schema(description = "Email пользователя", example = "test@mail.ru", requiredMode = Schema.RequiredMode.REQUIRED)
        String email
) {}