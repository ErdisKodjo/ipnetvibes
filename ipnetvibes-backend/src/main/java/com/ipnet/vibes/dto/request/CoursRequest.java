package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CoursRequest(@NotBlank String nom, @NotBlank String code, @NotNull UUID filiereId, @NotBlank String annee) {
}
