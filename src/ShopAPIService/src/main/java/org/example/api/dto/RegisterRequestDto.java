package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Данные для регистрации нового пользователя")
public record RegisterRequestDto(

        @NotBlank(message = "Email не может быть пустым")
        @Email(message = "Некорректный формат email")
        @Schema(description = "Email пользователя", example = "test@mail.ru", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,

        @NotBlank(message = "Пароль не может быть пустым")
        @Size(min = 6, message = "Пароль должен быть не менее 6 символов")
        @Schema(description = "Пароль пользователя", example = "qwerty123", requiredMode = Schema.RequiredMode.REQUIRED)
        String password,

        @NotBlank(message = "Имя не может быть пустым")
        @Size(max = 100, message = "Имя не должно превышать 100 символов")
        @Schema(description = "Имя пользователя", example = "Иван", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @NotBlank(message = "Фамилия не может быть пустой")
        @Size(max = 100, message = "Фамилия не должна превышать 100 символов")
        @Schema(description = "Фамилия пользователя", example = "Иванов", requiredMode = Schema.RequiredMode.REQUIRED)
        String surname,

        @NotBlank(message = "Номер телефона не может быть пустым")
        @Size(max = 20, message = "Номер телефона не должен превышать 20 символов")
        @Schema(description = "Номер телефона", example = "+79991234567", requiredMode = Schema.RequiredMode.REQUIRED)
        String phone
) {}