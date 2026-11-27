package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record EvenementRequest(
        @NotBlank String titre,
        @NotBlank String description,
        @NotBlank String lieu,
        @NotNull Instant debut,
        @NotNull Instant fin,
        int capacite
) {
}
