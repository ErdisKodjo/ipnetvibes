package com.ipnet.vibes.dto.request;

import tools.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;

public record TentativeRequest(@NotNull JsonNode reponses) {
}
