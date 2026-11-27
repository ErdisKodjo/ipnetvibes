package com.ipnet.vibes.service.impl;

import java.util.UUID;

public final class EvenementsModeration {

    private EvenementsModeration() {
    }

    public record ContenuSignale(UUID auteurId) {
    }

    public record SanctionAppliquee(UUID auteurId, String type) {
    }

    public record AnnonceDiffusee(UUID destinataireId, String titre, String message) {
    }
}
