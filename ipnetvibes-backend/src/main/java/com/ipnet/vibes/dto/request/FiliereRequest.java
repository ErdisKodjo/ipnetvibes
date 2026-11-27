package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;

public record FiliereRequest(@NotBlank String nom, @NotBlank String niveau) {
}
