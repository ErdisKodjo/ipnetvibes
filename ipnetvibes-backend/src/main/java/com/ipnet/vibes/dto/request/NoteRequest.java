package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record NoteRequest(
        @NotNull UUID etudiantId,
        UUID devoirId,
        @NotNull BigDecimal valeur,
        @NotNull BigDecimal bareme,
        String appreciation
) {
}
