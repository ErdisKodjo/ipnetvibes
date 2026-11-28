package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.CompteService;

import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.StatutCompte;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.CommentaireRepository;
import com.ipnet.vibes.repository.JetonRefreshRepository;
import com.ipnet.vibes.repository.MediaPublicationRepository;
import com.ipnet.vibes.repository.PublicationRepository;
import com.ipnet.vibes.repository.StoryRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.PisteAudit;
import com.ipnet.vibes.service.interfaces.JetonsRevoques;
import com.ipnet.vibes.service.interfaces.StockageFichiers;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class CompteServiceImpl implements CompteService {

    private final UtilisateurRepository utilisateurs;
    private final JetonRefreshRepository jetons;
    private final PisteAudit audit;
    private final JetonsRevoques revoques;
    private final PasswordEncoder motsDePasse;
    private final Clock clock;
    private final PublicationRepository publications;
    private final CommentaireRepository commentaires;
    private final StoryRepository stories;
    private final MediaPublicationRepository medias;
    private final StockageFichiers stockage;

    public CompteServiceImpl(UtilisateurRepository utilisateurs, JetonRefreshRepository jetons, PisteAudit audit,
                         JetonsRevoques revoques, PasswordEncoder motsDePasse, Clock clock,
                         PublicationRepository publications, CommentaireRepository commentaires,
                         StoryRepository stories, MediaPublicationRepository medias,
                         StockageFichiers stockage) {
        this.utilisateurs = utilisateurs;
        this.jetons = jetons;
        this.audit = audit;
        this.revoques = revoques;
        this.motsDePasse = motsDePasse;
        this.clock = clock;
        this.publications = publications;
        this.commentaires = commentaires;
        this.stories = stories;
        this.medias = medias;
        this.stockage = stockage;
    }

    @Transactional
    public void suspendre(UUID id) {
        Utilisateur utilisateur = charger(id);
        utilisateur.suspendre();
        jetons.revoquerTous(id);
        revoques.revoquerCompte(id, clock.instant());
        audit.noter(acteur(), "COMPTE_SUSPENDU", "UTILISATEUR", id.toString());
    }

    @Transactional
    public void activer(UUID id) {
        Utilisateur utilisateur = charger(id);
        utilisateur.activer();
        audit.noter(acteur(), "COMPTE_ACTIVE", "UTILISATEUR", id.toString());
    }

    @Transactional
    public void retirer(String motDePasse) {
        UUID id = acteur();
        Utilisateur utilisateur = utilisateurs.findByPublicId(id)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALIDE", "Session expirée ou révoquée"));
        if (!motsDePasse.matches(motDePasse, utilisateur.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "MOT_DE_PASSE_INVALIDE", "Le mot de passe ne correspond pas");
        }
        if (utilisateur.getRole() == RoleUtilisateur.ADMINISTRATEUR
                && utilisateurs.countByRoleAndStatut(RoleUtilisateur.ADMINISTRATEUR, StatutCompte.ACTIF) <= 1) {
            throw new ApiException(HttpStatus.CONFLICT, "DERNIER_ADMINISTRATEUR", "Le campus conserve au moins un administrateur actif");
        }
        audit.noter(id, "COMPTE_RETIRE", "UTILISATEUR", id.toString());
        utilisateur.retirer("retire-" + id + "@ipnet.local", motsDePasse.encode(UUID.randomUUID().toString()));
        jetons.revoquerTous(id);
        revoques.revoquerCompte(id, clock.instant());
    }

    /**
     * A9 — anonymisation pilotée par l'administration. Les contenus
     * personnels disparaissent (publications, commentaires, stories) ;
     * l'identité devient « Membre supprimé » ; les notes, l'audit et les
     * données académiques demeurent. Le compte n'est pas supprimé
     * physiquement : les publications d'autres membres référencent son
     * identifiant et l'intégrité du journal d'audit en dépend.
     */
    @Transactional
    public void anonymiser(UUID id) {
        Utilisateur utilisateur = charger(id);
        if (utilisateur.getRole() == RoleUtilisateur.ADMINISTRATEUR
                && utilisateurs.countByRoleAndStatut(RoleUtilisateur.ADMINISTRATEUR, StatutCompte.ACTIF) <= 1) {
            throw new ApiException(HttpStatus.CONFLICT, "DERNIER_ADMINISTRATEUR", "Le campus conserve au moins un administrateur actif");
        }
        audit.noter(acteur(), "COMPTE_ANONYMISE", "UTILISATEUR", id.toString());

        // Contenus personnels supprimés : publications (et leurs médias),
        // commentaires, stories.
        publications.findByAuteurIdOrderByCreeLeAsc(id).forEach(publication -> {
            medias.findByPublicationId(publication.getPublicId()).forEach(media ->
                    stockage.supprimer(media.getCleStockage()));
            medias.deleteByPublicationId(publication.getPublicId());
            commentaires.deleteByPublicationId(publication.getPublicId());
            publications.delete(publication);
        });
        commentaires.findByAuteurId(id).forEach(commentaires::delete);
        stories.findByAuteurId(id).forEach(stories::delete);

        // Identité anonymisée, connexion impossible, jetons révoqués.
        utilisateur.anonymiser("anonyme-" + id + "@ipnet.local", motsDePasse.encode(UUID.randomUUID().toString()));
        jetons.revoquerTous(id);
        revoques.revoquerCompte(id, clock.instant());
    }

    private Utilisateur charger(UUID id) {
        if (id.equals(acteur())) {
            throw new ApiException(HttpStatus.CONFLICT, "ACTION_REFUSEE", "Vous ne modifiez pas votre propre compte");
        }
        return utilisateurs.findByPublicId(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COMPTE_INTROUVABLE", "Compte introuvable"));
    }

    private UUID acteur() {
        return UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
    }
}
