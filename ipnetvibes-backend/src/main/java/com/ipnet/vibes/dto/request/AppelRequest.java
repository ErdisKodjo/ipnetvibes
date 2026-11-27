package com.ipnet.vibes.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AppelRequest(@NotNull LocalDate jour, @NotEmpty @Valid List<Ligne> lignes) {

    public record Ligne(@NotNull UUID etudiantId, @NotNull Boolean present) {
    }
}
