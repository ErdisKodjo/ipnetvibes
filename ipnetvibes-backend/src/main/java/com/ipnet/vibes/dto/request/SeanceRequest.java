package com.ipnet.vibes.dto.request;

import com.ipnet.vibes.entity.JourSemaine;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
import java.util.UUID;

public record SeanceRequest(
        @NotNull UUID filiereId,
        @NotNull UUID coursId,
        @NotBlank String salle,
        @NotNull JourSemaine jour,
        @NotNull LocalTime heureDebut,
        @NotNull LocalTime heureFin
) {
}
