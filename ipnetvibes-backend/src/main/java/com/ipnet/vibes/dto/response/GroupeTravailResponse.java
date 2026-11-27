package com.ipnet.vibes.dto.response;

import java.util.List;
import java.util.UUID;

public record GroupeTravailResponse(UUID publicId, String nom, List<Membre> membres) {

    public record Membre(UUID publicId, String nom, String prenom) {
    }
}
