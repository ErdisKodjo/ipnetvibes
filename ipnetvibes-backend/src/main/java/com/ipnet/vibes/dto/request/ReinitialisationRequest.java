package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ReinitialisationRequest(@NotBlank String token, @NotBlank String motDePasse) {
}
