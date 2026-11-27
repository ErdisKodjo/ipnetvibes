package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class Acteur {

    private final UtilisateurRepository utilisateurs;

    public Acteur(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    public Utilisateur courant() {
        String subject = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurs.findByPublicId(UUID.fromString(subject))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALIDE", "Session expirée ou révoquée"));
    }

    public static UUID filiere(Utilisateur utilisateur) {
        return utilisateur.getFiliere() == null ? null : utilisateur.getFiliere().getPublicId();
    }

    public static UUID groupe(Utilisateur utilisateur) {
        return utilisateur.getGroupe() == null ? null : utilisateur.getGroupe().getPublicId();
    }
}
