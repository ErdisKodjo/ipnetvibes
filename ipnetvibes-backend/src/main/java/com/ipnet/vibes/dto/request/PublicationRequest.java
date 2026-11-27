package com.ipnet.vibes.dto.request;

import com.ipnet.vibes.entity.Visibilite;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PublicationRequest(@NotBlank String texte, @NotNull Visibilite visibilite) {
}
