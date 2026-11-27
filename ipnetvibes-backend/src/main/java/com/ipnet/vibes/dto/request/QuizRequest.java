package com.ipnet.vibes.dto.request;

import tools.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record QuizRequest(@NotBlank String titre, int tentativesMax, int dureeMin, @NotNull JsonNode questions) {
}
