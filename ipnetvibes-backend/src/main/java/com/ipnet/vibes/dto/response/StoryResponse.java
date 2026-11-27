package com.ipnet.vibes.dto.response;

import java.time.Instant;
import java.util.UUID;

public record StoryResponse(UUID publicId, UUID auteurId, String nom, String prenom, String texte, Instant expireLe) {
}
