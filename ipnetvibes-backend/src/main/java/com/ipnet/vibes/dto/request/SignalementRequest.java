package com.ipnet.vibes.dto.request;

import com.ipnet.vibes.entity.TypeCible;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record SignalementRequest(@NotNull TypeCible cibleType, @NotNull UUID cibleId, @NotBlank String motif) {
}
