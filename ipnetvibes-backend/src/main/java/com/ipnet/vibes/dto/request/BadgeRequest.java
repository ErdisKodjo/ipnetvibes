package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BadgeRequest(@NotBlank @Size(max = 80) String nom, @NotBlank @Size(max = 300) String description) {
}
