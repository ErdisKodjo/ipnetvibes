package com.ipnet.vibes.service.impl;

import java.time.Instant;
import java.util.UUID;

public final class SignauxMessagerie {

    private SignauxMessagerie() {
    }

    public record MessageRecu(UUID destinataireId, String apercu) {
    }

    public record TempsReel(String type, UUID destinataireId, UUID conversationId, UUID auteurId, String texte, Instant horodatage) {
    }
}
