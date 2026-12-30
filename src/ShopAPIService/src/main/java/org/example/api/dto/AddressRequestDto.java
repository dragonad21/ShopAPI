package org.example.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Данные для создания (POST) и полного обновления (PUT)")
public record AddressRequestDto(

        @Size(min = 2, max = 2, message = "Код страны должен состоять из 2 букв")
        @Schema(description = "Двухбуквенный код страны", example = "RU")
        String country,

        @NotBlank(message = "Город не может быть пустым")
        @Size(max = 100, message = "Название города не должно превышать 100 символов")
        @Schema(description = "Название города", example = "Москва", requiredMode = Schema.RequiredMode.REQUIRED)
        String city,

        @NotBlank(message = "Улица не может быть пустой")
        @Size(max = 100, message = "Название улицы не должно превышать 100 символов")
        @Schema(description = "Улица и номер дома", example = "Ленина 42", requiredMode = Schema.RequiredMode.REQUIRED)
        String street
) {}