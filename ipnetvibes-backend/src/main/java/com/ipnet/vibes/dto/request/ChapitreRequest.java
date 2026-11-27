package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ChapitreRequest(@NotBlank String titre, int ordre) {
}
