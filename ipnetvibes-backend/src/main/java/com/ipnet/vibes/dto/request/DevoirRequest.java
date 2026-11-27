package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public record DevoirRequest(
        @NotBlank String titre,
        @NotBlank String consigne,
        @NotNull Instant dateLimite,
        @NotNull BigDecimal bareme,
        boolean autoriseRetard
) {
}
