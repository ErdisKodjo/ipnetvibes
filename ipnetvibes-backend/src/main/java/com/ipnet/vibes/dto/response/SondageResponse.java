package com.ipnet.vibes.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SondageResponse(UUID publicId, String question, Instant cloture, boolean ouvert, UUID choix,
                              List<Option> options) {

    public record Option(UUID publicId, String libelle, long voix) {
    }
}
