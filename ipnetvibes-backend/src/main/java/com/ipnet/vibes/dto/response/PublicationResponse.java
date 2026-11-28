package com.ipnet.vibes.dto.response;

import com.ipnet.vibes.entity.Visibilite;

import java.time.Instant;
import java.util.UUID;

public record PublicationResponse(UUID publicId, UUID auteurId, String texte, Visibilite visibilite, Instant creeLe,
                                  Instant modifieLe) {

}
