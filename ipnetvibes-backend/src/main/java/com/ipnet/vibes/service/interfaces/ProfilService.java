package com.ipnet.vibes.service.interfaces;

import java.util.UUID;

public interface ProfilService {

public record Profil(UUID publicId, String email, String nom, String prenom, String role, UUID filiereId) {
}

public record Annuaire(UUID publicId, String nom, String prenom, String role) {
}

    Profil courant();
    Profil modifier(String nom, String prenom);
    Annuaire parEmail(String email);
}
