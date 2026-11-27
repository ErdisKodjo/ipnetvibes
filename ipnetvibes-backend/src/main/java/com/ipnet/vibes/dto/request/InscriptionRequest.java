package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;

public record InscriptionRequest(
        @NotBlank String token,
        @NotBlank String motDePasse,
        @NotBlank String nom,
        @NotBlank String prenom
) {
}
