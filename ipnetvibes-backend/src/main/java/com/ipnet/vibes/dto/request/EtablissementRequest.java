package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;

public record EtablissementRequest(@NotBlank String nom, @NotBlank String fuseau, @NotBlank String annee) {
}
