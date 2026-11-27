package com.ipnet.vibes.service.interfaces;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ClubService {

    record Vue(UUID publicId, String nom, boolean prive, long membres, boolean membre) {
    }

    record PublicationVue(UUID publicId, UUID auteurId, String nom, String prenom, String texte, Instant creeLe) {
    }

    Vue creer(String nom, boolean prive);

    List<Vue> visibles();

    Vue adherer(UUID clubId);

    Vue inviter(UUID clubId, UUID utilisateurId);

    Vue quitter(UUID clubId);

    PublicationVue publier(UUID clubId, String texte);

    List<PublicationVue> publications(UUID clubId);
}
