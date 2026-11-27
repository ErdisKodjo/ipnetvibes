package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.AnnonceService;

import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.entity.Annonce;
import com.ipnet.vibes.repository.AnnonceRepository;
import com.ipnet.vibes.service.interfaces.PisteAudit;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class AnnonceServiceImpl implements AnnonceService {

    private final AnnonceRepository annonces;
    private final UtilisateurRepository utilisateurs;
    private final PisteAudit audit;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public AnnonceServiceImpl(AnnonceRepository annonces, UtilisateurRepository utilisateurs, PisteAudit audit,
                          ApplicationEventPublisher events, Clock clock) {
        this.annonces = annonces;
        this.utilisateurs = utilisateurs;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public Annonce publier(String titre, String message, boolean prioritaire, RoleUtilisateur role, UUID filiereId, UUID groupeId) {
        Utilisateur auteur = courant();
        Annonce annonce = annonces.save(new Annonce(
                auteur.getPublicId(), titre.trim(), message.trim(), prioritaire, role, filiereId, groupeId, clock.instant()));
        for (Utilisateur destinataire : utilisateurs.findAll()) {
            if (vise(annonce, destinataire)) {
                events.publishEvent(new EvenementsModeration.AnnonceDiffusee(destinataire.getPublicId(), annonce.getTitre(), annonce.getMessage()));
            }
        }
        audit.noter(auteur.getPublicId(), "ANNONCE", "ANNONCE", annonce.getPublicId().toString());
        return annonce;
    }

    @Transactional(readOnly = true)
    public List<Annonce> visibles() {
        Utilisateur lecteur = courant();
        return annonces.findAllByOrderByCreeLeDesc().stream().filter(annonce -> vise(annonce, lecteur)).toList();
    }

    private boolean vise(Annonce annonce, Utilisateur utilisateur) {
        if (annonce.getRoleCible() != null && annonce.getRoleCible() != utilisateur.getRole()) {
            return false;
        }
        if (annonce.getFiliereId() != null && (utilisateur.getFiliere() == null || !annonce.getFiliereId().equals(utilisateur.getFiliere().getPublicId()))) {
            return false;
        }
        return annonce.getGroupeId() == null || (utilisateur.getGroupe() != null && annonce.getGroupeId().equals(utilisateur.getGroupe().getPublicId()));
    }

    private Utilisateur courant() {
        String subject = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurs.findByPublicId(UUID.fromString(subject))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALIDE", "Session expirée ou révoquée"));
    }
}
