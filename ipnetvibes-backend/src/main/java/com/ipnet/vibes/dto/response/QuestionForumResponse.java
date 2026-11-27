package com.ipnet.vibes.dto.response;

import java.time.Instant;
import java.util.UUID;

public record QuestionForumResponse(UUID publicId, UUID auteurId, String nom, String prenom, String titre, String texte,
                                    Instant creeLe, long reponses) {
}
