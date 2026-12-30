package org.example.domain.enums;

import io.swagger.v3.oas.annotations.media.Schema;

public enum Gender {
    @Schema(description = "Мужской")
    M,
    @Schema(description = "Женский")
    F
}
