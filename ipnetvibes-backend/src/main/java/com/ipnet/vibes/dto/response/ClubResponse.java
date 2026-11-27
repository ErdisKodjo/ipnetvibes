package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record ClubResponse(UUID publicId, String nom, boolean prive, long membres, boolean membre) {
}
