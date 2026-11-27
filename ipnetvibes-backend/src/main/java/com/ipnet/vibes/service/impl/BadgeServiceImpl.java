package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Badge;
import com.ipnet.vibes.entity.BadgeObtenu;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.BadgeObtenuRepository;
import com.ipnet.vibes.repository.BadgeRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.BadgeService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class BadgeServiceImpl implements BadgeService {

    private final BadgeRepository badges;
    private final BadgeObtenuRepository obtenus;
    private final UtilisateurRepository utilisateurs;
    private final AccesCours acces;

    public BadgeServiceImpl(BadgeRepository badges, BadgeObtenuRepository obtenus,
                            UtilisateurRepository utilisateurs, AccesCours acces) {
        this.badges = badges;
        this.obtenus = obtenus;
        this.utilisateurs = utilisateurs;
        this.acces = acces;
    }

    @Transactional
    public Vue creer(String nom, String description) {
        exigerAttribution();
        String titre = nom.trim();
        if (badges.existsByNomIgnoreCase(titre)) {
            throw new ApiException(HttpStatus.CONFLICT, "BADGE_EXISTANT", "Un badge porte déjà ce nom");
        }
        return vue(badges.save(new Badge(titre, description.trim())));
    }

    @Transactional(readOnly = true)
    public List<Vue> catalogue() {
        acces.courant();
        return badges.findAllByOrderByNomAsc().stream().map(this::vue).toList();
    }

    @Transactional(readOnly = true)
    public List<Vue> miens() {
        UUID moi = acces.courant().getPublicId();
        return obtenus.findByUtilisateurId(moi).stream()
                .map(obtenu -> badges.findByPublicId(obtenu.getBadgeId()).orElse(null))
                .filter(badge -> badge != null)
                .sorted(Comparator.comparing(Badge::getNom))
                .map(this::vue)
                .toList();
    }

    @Transactional
    public Vue attribuer(UUID badgeId, UUID etudiantId) {
        exigerAttribution();
        Badge badge = badges.findByPublicId(badgeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BADGE_INTROUVABLE", "Badge introuvable"));
        Utilisateur etudiant = utilisateurs.findByPublicId(etudiantId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PERSONNE_INTROUVABLE", "Compte introuvable"));
        if (etudiant.getRole() != RoleUtilisateur.ETUDIANT) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ROLE_INVALIDE", "Un badge se décerne à un étudiant");
        }
        if (obtenus.existsByBadgeIdAndUtilisateurId(badgeId, etudiantId)) {
            throw new ApiException(HttpStatus.CONFLICT, "BADGE_DEJA_OBTENU", "Cet étudiant a déjà ce badge");
        }
        obtenus.save(new BadgeObtenu(badgeId, etudiantId));
        return vue(badge);
    }

    private void exigerAttribution() {
        RoleUtilisateur role = acces.courant().getRole();
        if (role != RoleUtilisateur.ENSEIGNANT
                && role != RoleUtilisateur.ADMINISTRATIF
                && role != RoleUtilisateur.ADMINISTRATEUR) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "L'attribution des badges est réservée à l'équipe enseignante et à l'administration");
        }
    }

    private Vue vue(Badge badge) {
        return new Vue(badge.getPublicId(), badge.getNom(), badge.getDescription());
    }
}
