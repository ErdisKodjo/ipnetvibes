package com.ipnet.vibes.service.interfaces;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface StoryService {

    record Vue(UUID publicId, UUID auteurId, String nom, String prenom, String texte, Instant expireLe) {
    }

    Vue publier(String texte, Instant expireLe);

    List<Vue> visibles();
}
