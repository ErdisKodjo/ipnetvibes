package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Club;
import com.ipnet.vibes.entity.MembreClub;
import com.ipnet.vibes.entity.Publication;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.entity.Visibilite;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.ClubRepository;
import com.ipnet.vibes.repository.MembreClubRepository;
import com.ipnet.vibes.repository.PublicationRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.ClubService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class ClubServiceImpl implements ClubService {

    private final ClubRepository clubs;
    private final MembreClubRepository membres;
    private final PublicationRepository publications;
    private final UtilisateurRepository utilisateurs;
    private final Acteur acteur;
    private final Clock clock;

    public ClubServiceImpl(ClubRepository clubs, MembreClubRepository membres, PublicationRepository publications,
                           UtilisateurRepository utilisateurs, Acteur acteur, Clock clock) {
        this.clubs = clubs;
        this.membres = membres;
        this.publications = publications;
        this.utilisateurs = utilisateurs;
        this.acteur = acteur;
        this.clock = clock;
    }

    @Transactional
    public Vue creer(String nom, boolean prive) {
        Utilisateur auteur = campus();
        String titre = nom.trim();
        if (clubs.existsByNomIgnoreCase(titre)) {
            throw new ApiException(HttpStatus.CONFLICT, "CLUB_EXISTANT", "Un club porte déjà ce nom");
        }
        Club club = clubs.save(new Club(titre, prive));
        membres.save(new MembreClub(club.getPublicId(), auteur.getPublicId()));
        return vue(club, auteur.getPublicId());
    }

    @Transactional(readOnly = true)
    public List<Vue> visibles() {
        UUID moi = campus().getPublicId();
        return clubs.findAllByOrderByNomAsc().stream()
                .filter(club -> !club.isPrive() || membres.existsByClubIdAndUtilisateurId(club.getPublicId(), moi))
                .map(club -> vue(club, moi))
                .toList();
    }

    @Transactional
    public Vue adherer(UUID clubId) {
        Utilisateur utilisateur = campus();
        Club club = trouver(clubId);
        if (club.isPrive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Un club privé accueille ses membres sur invitation");
        }
        if (membres.existsByClubIdAndUtilisateurId(clubId, utilisateur.getPublicId())) {
            throw new ApiException(HttpStatus.CONFLICT, "MEMBRE_EXISTANT", "Vous êtes déjà membre de ce club");
        }
        membres.save(new MembreClub(clubId, utilisateur.getPublicId()));
        return vue(club, utilisateur.getPublicId());
    }

    @Transactional
    public Vue inviter(UUID clubId, UUID utilisateurId) {
        Utilisateur acteurCourant = campus();
        Club club = trouver(clubId);
        if (!club.isPrive()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CLUB_OUVERT", "Un club ouvert s'utilise avec l'adhésion");
        }
        if (!membres.existsByClubIdAndUtilisateurId(clubId, acteurCourant.getPublicId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul un membre invite dans le club");
        }
        Utilisateur invite = utilisateurs.findByPublicId(utilisateurId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PERSONNE_INTROUVABLE", "Compte introuvable"));
        if (invite.getRole() == RoleUtilisateur.PARENT) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ROLE_LIEN", "Un compte parent reste en dehors des clubs");
        }
        if (membres.existsByClubIdAndUtilisateurId(clubId, utilisateurId)) {
            throw new ApiException(HttpStatus.CONFLICT, "MEMBRE_EXISTANT", "Cette personne est déjà membre du club");
        }
        membres.save(new MembreClub(clubId, utilisateurId));
        return vue(club, acteurCourant.getPublicId());
    }

    @Transactional
    public Vue quitter(UUID clubId) {
        Utilisateur utilisateur = campus();
        Club club = trouver(clubId);
        MembreClub membre = membres.findByClubIdAndUtilisateurId(clubId, utilisateur.getPublicId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBRE_INTROUVABLE", "Vous n'êtes pas membre de ce club"));
        membres.delete(membre);
        return vue(club, utilisateur.getPublicId());
    }

    @Transactional
    public PublicationVue publier(UUID clubId, String texte) {
        Utilisateur auteur = campus();
        Club club = trouver(clubId);
        if (!membres.existsByClubIdAndUtilisateurId(clubId, auteur.getPublicId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul un membre publie dans le club");
        }
        Publication publication = publications.save(new Publication(
                auteur.getPublicId(), texte.trim(), Visibilite.PRIVE, null, null, club.getPublicId(), clock.instant()));
        return new PublicationVue(publication.getPublicId(), auteur.getPublicId(), auteur.getNom(), auteur.getPrenom(),
                publication.getContenu(), publication.getCreeLe());
    }

    @Transactional(readOnly = true)
    public List<PublicationVue> publications(UUID clubId) {
        Utilisateur lecteur = campus();
        Club club = trouver(clubId);
        boolean membre = membres.existsByClubIdAndUtilisateurId(clubId, lecteur.getPublicId());
        if (club.isPrive() && !membre) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Ce club est réservé à ses membres");
        }
        return publications.findByClubIdOrderByCreeLeDesc(clubId).stream()
                .map(publication -> {
                    Utilisateur auteur = utilisateurs.findByPublicId(publication.getAuteurId()).orElseThrow();
                    return new PublicationVue(publication.getPublicId(), auteur.getPublicId(), auteur.getNom(), auteur.getPrenom(),
                            publication.getContenu(), publication.getCreeLe());
                })
                .toList();
    }

    private Utilisateur campus() {
        Utilisateur utilisateur = acteur.courant();
        if (utilisateur.getRole() == RoleUtilisateur.PARENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Les clubs sont réservés au campus");
        }
        return utilisateur;
    }

    private Club trouver(UUID clubId) {
        return clubs.findByPublicId(clubId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CLUB_INTROUVABLE", "Club introuvable"));
    }

    private Vue vue(Club club, UUID lecteurId) {
        return new Vue(club.getPublicId(), club.getNom(), club.isPrive(), membres.countByClubId(club.getPublicId()),
                membres.existsByClubIdAndUtilisateurId(club.getPublicId(), lecteurId));
    }
}
