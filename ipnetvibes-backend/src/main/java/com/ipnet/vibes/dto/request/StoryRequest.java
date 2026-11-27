package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record StoryRequest(@NotBlank @Size(max = 500) String texte, @NotNull Instant expireLe) {
}
