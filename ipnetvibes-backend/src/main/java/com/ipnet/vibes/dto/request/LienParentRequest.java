package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record LienParentRequest(@NotNull UUID parentId, @NotNull UUID etudiantId) {
}
