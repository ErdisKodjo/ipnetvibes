package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.SignalementService;

import com.ipnet.vibes.service.interfaces.CommandeModeration;

import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.repository.MessageRepository;
import com.ipnet.vibes.entity.Sanction;
import com.ipnet.vibes.entity.Signalement;
import com.ipnet.vibes.entity.StatutSignalement;
import com.ipnet.vibes.entity.TypeCible;
import com.ipnet.vibes.entity.TypeSanction;
import com.ipnet.vibes.repository.SanctionRepository;
import com.ipnet.vibes.repository.SignalementRepository;
import com.ipnet.vibes.service.interfaces.PisteAudit;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.CommentaireRepository;
import com.ipnet.vibes.repository.PublicationRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SignalementServiceImpl implements SignalementService {

    private final SignalementRepository signalements;
    private final SanctionRepository sanctions;
    private final PublicationRepository publications;
    private final CommentaireRepository commentaires;
    private final MessageRepository messages;
    private final UtilisateurRepository utilisateurs;
    private final PisteAudit audit;
    private final ApplicationEventPublisher events;
    private final Clock clock;
    private final Map<TypeSanction, CommandeModeration> commandes = new EnumMap<>(TypeSanction.class);

    public SignalementServiceImpl(SignalementRepository signalements, SanctionRepository sanctions,
                              PublicationRepository publications, CommentaireRepository commentaires,
                              MessageRepository messages, UtilisateurRepository utilisateurs, PisteAudit audit,
                              ApplicationEventPublisher events, Clock clock, List<CommandeModeration> commandes) {
        this.signalements = signalements;
        this.sanctions = sanctions;
        this.publications = publications;
        this.commentaires = commentaires;
        this.messages = messages;
        this.utilisateurs = utilisateurs;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
        commandes.forEach(commande -> this.commandes.put(commande.type(), commande));
    }

    @Transactional
    public Signalement deposer(TypeCible type, UUID cibleId, String motif) {
        UUID auteur = auteurDe(type, cibleId);
        Utilisateur rapporteur = courant();
        Signalement signalement = signalements.save(new Signalement(
                rapporteur.getPublicId(), type, cibleId, motif.trim(), clock.instant()));
        if (!auteur.equals(rapporteur.getPublicId())) {
            events.publishEvent(new EvenementsModeration.ContenuSignale(auteur));
        }
        return signalement;
    }

    @Transactional(readOnly = true)
    public List<Signalement> file() {
        Utilisateur lecteur = courant();
        if (lecteur.getRole() == RoleUtilisateur.ADMINISTRATEUR) {
            return signalements.findAllByOrderByCreeLeDesc();
        }
        return signalements.findByRapporteurIdOrderByCreeLeDesc(lecteur.getPublicId());
    }

    @Transactional
    public Signalement prendre(UUID id) {
        Signalement signalement = trouver(id);
        if (signalement.getStatut() != StatutSignalement.OUVERT) {
            throw new ApiException(HttpStatus.CONFLICT, "TRANSITION_REFUSEE", "Seul un signalement ouvert peut être pris en charge");
        }
        signalement.prendreEnCharge();
        audit.noter(courant().getPublicId(), "SIGNALEMENT_PRIS", "SIGNALEMENT", id.toString());
        return signalement;
    }

    @Transactional
    public Sanction sanctionner(UUID publicId, TypeSanction type, Integer dureeHeures) {
        Signalement signalement = trouver(publicId);
        if (signalement.getStatut() != StatutSignalement.EN_COURS) {
            throw new ApiException(HttpStatus.CONFLICT, "TRANSITION_REFUSEE", "La sanction porte sur un dossier en cours");
        }
        Instant fin = null;
        if (type == TypeSanction.BANNIR_TEMPORAIREMENT) {
            if (dureeHeures == null || dureeHeures < 1) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "DUREE_REQUISE", "Un bannissement temporaire indique une durée en heures");
            }
            fin = clock.instant().plusSeconds(dureeHeures * 3600L);
        }
        UUID auteur = auteurDe(signalement.getCibleType(), signalement.getCibleId());
        commandes.get(type).executer(new Cible(signalement.getCibleType(), signalement.getCibleId(), auteur), fin);
        Sanction sanction = sanctions.save(new Sanction(
                publicId, type, clock.instant(), fin, signalement.getMotif()));
        signalement.traiter();
        audit.noter(courant().getPublicId(), "SANCTION_" + type.name(), "SIGNALEMENT", publicId.toString());
        if (!auteur.equals(courant().getPublicId())) {
            events.publishEvent(new EvenementsModeration.SanctionAppliquee(auteur, type.name()));
        }
        return sanction;
    }

    private UUID auteurDe(TypeCible type, UUID cibleId) {
        return switch (type) {
            case PUBLICATION -> publications.findByPublicId(cibleId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CIBLE_INTROUVABLE", "Publication introuvable"))
                    .getAuteurId();
            case COMMENTAIRE -> commentaires.findByPublicId(cibleId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CIBLE_INTROUVABLE", "Commentaire introuvable"))
                    .getAuteurId();
            case MESSAGE -> messages.findByPublicId(cibleId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CIBLE_INTROUVABLE", "Message introuvable"))
                    .getAuteurId();
        };
    }

    private Signalement trouver(UUID id) {
        return signalements.findByPublicId(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SIGNALEMENT_INTROUVABLE", "Signalement introuvable"));
    }

    private Utilisateur courant() {
        String subject = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurs.findByPublicId(UUID.fromString(subject))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALIDE", "Session expirée ou révoquée"));
    }
}
