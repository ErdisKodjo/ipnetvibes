package com.ipnet.vibes.service.interfaces;

import java.util.List;
import java.util.UUID;

public interface BadgeService {

    record Vue(UUID publicId, String nom, String description) {
    }

    Vue creer(String nom, String description);

    List<Vue> catalogue();

    List<Vue> miens();

    Vue attribuer(UUID badgeId, UUID etudiantId);
}
