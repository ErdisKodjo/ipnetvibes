package com.ipnet.vibes.dto.response;

import com.ipnet.vibes.entity.TypeReaction;
import java.util.UUID;

public record ReactionResponse(UUID publicId, TypeReaction type) {
}
