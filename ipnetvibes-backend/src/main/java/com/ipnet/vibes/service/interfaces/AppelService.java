package com.ipnet.vibes.service.interfaces;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AppelService {

    record Ligne(UUID publicId, UUID etudiantId, String nom, String prenom, boolean present, boolean saisi, LocalDate jour) {
    }

    record Saisie(UUID etudiantId, boolean present) {
    }

    List<Ligne> consulter(UUID seanceId, LocalDate jour);

    List<Ligne> enregistrer(UUID seanceId, LocalDate jour, List<Saisie> lignes);
}
