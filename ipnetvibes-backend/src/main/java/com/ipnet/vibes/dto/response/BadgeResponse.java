package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record BadgeResponse(UUID publicId, String nom, String description) {
}
