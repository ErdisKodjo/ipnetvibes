package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record ProfilResponse(UUID publicId, String email, String nom, String prenom, String role, UUID filiereId) {
}
