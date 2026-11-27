package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfilRequest(@NotBlank @Size(max = 120) String nom, @NotBlank @Size(max = 120) String prenom) {
}
