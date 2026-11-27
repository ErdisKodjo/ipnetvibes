package com.ipnet.vibes.dto.request;

import com.ipnet.vibes.entity.TypeReaction;
import jakarta.validation.constraints.NotNull;

public record ReactionRequest(@NotNull TypeReaction type) {
}
