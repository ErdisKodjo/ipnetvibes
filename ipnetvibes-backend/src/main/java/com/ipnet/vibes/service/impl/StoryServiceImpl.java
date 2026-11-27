package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Story;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.StoryRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.StoryService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class StoryServiceImpl implements StoryService {

    private static final Duration DUREE_MAX = Duration.ofHours(24);

    private final StoryRepository stories;
    private final UtilisateurRepository utilisateurs;
    private final Acteur acteur;
    private final Clock clock;

    public StoryServiceImpl(StoryRepository stories, UtilisateurRepository utilisateurs, Acteur acteur, Clock clock) {
        this.stories = stories;
        this.utilisateurs = utilisateurs;
        this.acteur = acteur;
        this.clock = clock;
    }

    @Transactional
    public Vue publier(String texte, Instant expireLe) {
        Utilisateur auteur = campus();
        Instant maintenant = clock.instant();
        if (!expireLe.isAfter(maintenant) || expireLe.isAfter(maintenant.plus(DUREE_MAX))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "EXPIRATION_INVALIDE", "Une story expire dans les 24 heures");
        }
        return vue(stories.save(new Story(auteur.getPublicId(), texte.trim(), expireLe)));
    }

    @Transactional(readOnly = true)
    public List<Vue> visibles() {
        campus();
        return stories.findByExpireLeAfterOrderByExpireLeAsc(clock.instant()).stream().map(this::vue).toList();
    }

    private Utilisateur campus() {
        Utilisateur utilisateur = acteur.courant();
        if (utilisateur.getRole() == RoleUtilisateur.PARENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Les stories sont réservées au campus");
        }
        return utilisateur;
    }

    private Vue vue(Story story) {
        Utilisateur auteur = utilisateurs.findByPublicId(story.getAuteurId()).orElseThrow();
        return new Vue(story.getPublicId(), auteur.getPublicId(), auteur.getNom(), auteur.getPrenom(),
                story.getTexte(), story.getExpireLe());
    }
}
