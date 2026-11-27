package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Cours;
import com.ipnet.vibes.repository.CoursRepository;
import com.ipnet.vibes.repository.InscriptionCoursRepository;
import com.ipnet.vibes.repository.LienParentRepository;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AccesCours {

    private final UtilisateurRepository utilisateurs;
    private final CoursRepository cours;
    private final InscriptionCoursRepository inscriptions;
    private final LienParentRepository liens;

    public AccesCours(UtilisateurRepository utilisateurs, CoursRepository cours, InscriptionCoursRepository inscriptions,
                      LienParentRepository liens) {
        this.utilisateurs = utilisateurs;
        this.cours = cours;
        this.inscriptions = inscriptions;
        this.liens = liens;
    }

    public Utilisateur courant() {
        String subject = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurs.findByPublicId(UUID.fromString(subject))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALIDE", "Session expirée ou révoquée"));
    }

    public Cours lire(UUID coursId) {
        return cours.findByPublicId(coursId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COURS_INTROUVABLE", "Cours introuvable"));
    }

    public Cours exigerLecture(UUID coursId) {
        Cours trouve = lire(coursId);
        Utilisateur utilisateur = courant();
        if (peutGerer(utilisateur, trouve) || inscriptions.existsByCoursIdAndEtudiantId(coursId, utilisateur.getPublicId())) {
            return trouve;
        }
        if (utilisateur.getRole() == RoleUtilisateur.PARENT && enfantInscrit(utilisateur.getPublicId(), coursId)) {
            return trouve;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Vous n'êtes pas inscrit à ce cours");
    }

    public Cours exigerGestion(UUID coursId) {
        Cours trouve = lire(coursId);
        if (!peutGerer(courant(), trouve)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul l'enseignant du cours peut modifier ce contenu");
        }
        return trouve;
    }

    private boolean enfantInscrit(UUID parentId, UUID coursId) {
        return liens.findByParentId(parentId).stream()
                .anyMatch(lien -> inscriptions.existsByCoursIdAndEtudiantId(coursId, lien.getEtudiantId()));
    }

    public boolean peutGerer(Utilisateur utilisateur, Cours cours) {
        return utilisateur.getRole() == RoleUtilisateur.ADMINISTRATEUR
                || cours.getEnseignantId().equals(utilisateur.getPublicId());
    }
}
