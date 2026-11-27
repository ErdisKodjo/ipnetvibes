package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record EnfantResponse(UUID publicId, String nom, String prenom, UUID filiereId) {
}
