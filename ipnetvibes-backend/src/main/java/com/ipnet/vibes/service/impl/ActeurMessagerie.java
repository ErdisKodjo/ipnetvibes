package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ActeurMessagerie {

    private final UtilisateurRepository utilisateurs;

    public ActeurMessagerie(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    public Utilisateur courant() {
        String subject = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurs.findByPublicId(UUID.fromString(subject))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALIDE", "Session expirée ou révoquée"));
    }
}
