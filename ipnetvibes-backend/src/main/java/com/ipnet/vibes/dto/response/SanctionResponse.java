package com.ipnet.vibes.dto.response;

import com.ipnet.vibes.entity.TypeSanction;
import java.time.Instant;
import java.util.UUID;

public record SanctionResponse(UUID publicId, TypeSanction type, Instant debut, Instant fin) {
}
