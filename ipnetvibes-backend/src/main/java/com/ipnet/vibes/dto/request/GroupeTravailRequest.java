package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GroupeTravailRequest(@NotBlank @Size(max = 120) String nom) {
}
