package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record AnnuaireResponse(UUID publicId, String nom, String prenom, String role) {
}
