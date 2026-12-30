package org.example.api.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductUpdateEventDto(
        @JsonProperty("productId") UUID productId,
        @JsonProperty("price") BigDecimal price,
        @JsonProperty("availableStock") Integer availableStock
) {}