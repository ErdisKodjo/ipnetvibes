package com.ipnet.vibes.dto.request;

import com.ipnet.vibes.entity.TypeSanction;
import jakarta.validation.constraints.NotNull;

public record SanctionRequest(@NotNull TypeSanction type, Integer dureeHeures) {
}
