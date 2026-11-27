package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClubRequest(@NotBlank @Size(max = 120) String nom, @NotNull Boolean prive) {
}
