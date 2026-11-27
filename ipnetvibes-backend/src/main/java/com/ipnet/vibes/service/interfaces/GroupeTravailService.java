package com.ipnet.vibes.service.interfaces;

import java.util.List;
import java.util.UUID;

public interface GroupeTravailService {

    record Membre(UUID publicId, String nom, String prenom) {
    }

    record Vue(UUID publicId, String nom, List<Membre> membres) {
    }

    Vue creer(UUID coursId, String nom);

    List<Vue> duCours(UUID coursId);

    Vue ajouter(UUID groupeId, UUID etudiantId);

    Vue retirer(UUID groupeId, UUID etudiantId);
}
