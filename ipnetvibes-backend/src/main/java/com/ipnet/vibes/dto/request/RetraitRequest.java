package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RetraitRequest(@NotBlank String motDePasse) {
}
