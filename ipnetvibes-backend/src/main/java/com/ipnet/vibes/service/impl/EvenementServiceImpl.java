package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.EvenementService;

import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.entity.Evenement;
import com.ipnet.vibes.entity.InscriptionEvenement;
import com.ipnet.vibes.entity.StatutEvenement;
import com.ipnet.vibes.repository.EvenementRepository;
import com.ipnet.vibes.repository.InscriptionEvenementRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class EvenementServiceImpl implements EvenementService {

    private final EvenementRepository evenements;
    private final InscriptionEvenementRepository inscriptions;
    private final Acteur acteur;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public EvenementServiceImpl(EvenementRepository evenements, InscriptionEvenementRepository inscriptions,
                            Acteur acteur, ApplicationEventPublisher events, Clock clock) {
        this.evenements = evenements;
        this.inscriptions = inscriptions;
        this.acteur = acteur;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public Evenement creer(String titre, String description, String lieu, Instant debut, Instant fin, int capacite) {
        if (!fin.isAfter(debut) || capacite < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "EVENEMENT_INVALIDE", "La fin suit le début, et la capacité est d'au moins une place");
        }
        return evenements.save(new Evenement(
                acteur.courant().getPublicId(), titre.trim(), description.trim(), lieu.trim(), debut, fin, capacite));
    }

    @Transactional(readOnly = true)
    public List<Evenement> visibles() {
        List<Evenement> liste = new ArrayList<>(evenements.findByStatutOrderByDebutAsc(StatutEvenement.PUBLIE));
        liste.addAll(evenements.findByOrganisateurIdAndStatutOrderByDebutAsc(
                acteur.courant().getPublicId(), StatutEvenement.BROUILLON));
        return liste;
    }

    @Transactional(readOnly = true)
    public Evenement lire(UUID id) {
        return trouver(id);
    }

    @Transactional
    public Evenement publier(UUID id) {
        Evenement evenement = exigerOrganisateur(id);
        if (evenement.getStatut() != StatutEvenement.BROUILLON) {
            throw new ApiException(HttpStatus.CONFLICT, "TRANSITION_REFUSEE", "Seul un brouillon peut être publié");
        }
        evenement.publier();
        return evenement;
    }

    @Transactional
    public Evenement terminer(UUID id) {
        Evenement evenement = exigerOrganisateur(id);
        if (evenement.getStatut() != StatutEvenement.PUBLIE) {
            throw new ApiException(HttpStatus.CONFLICT, "TRANSITION_REFUSEE", "Seul un événement publié peut être terminé");
        }
        evenement.terminer();
        return evenement;
    }

    @Transactional
    public void inscrire(UUID id) {
        Evenement evenement = trouver(id);
        if (evenement.getStatut() != StatutEvenement.PUBLIE) {
            throw new ApiException(HttpStatus.CONFLICT, "EVENEMENT_NON_PUBLIE", "Les inscriptions sont ouvertes sur un événement publié");
        }
        if (!clock.instant().isBefore(evenement.getDebut())) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "INSCRIPTION_FERMEE", "L'événement a déjà commencé");
        }
        Utilisateur participant = acteur.courant();
        if (inscriptions.existsByEvenementIdAndParticipantId(id, participant.getPublicId())) {
            throw new ApiException(HttpStatus.CONFLICT, "DEJA_INSCRIT", "Vous êtes déjà inscrit");
        }
        if (inscriptions.countByEvenementId(id) >= evenement.getCapacite()) {
            throw new ApiException(HttpStatus.CONFLICT, "COMPLET", "Il n'y a plus de place");
        }
        inscriptions.save(new InscriptionEvenement(id, participant.getPublicId()));
        if (!evenement.getOrganisateurId().equals(participant.getPublicId())) {
            events.publishEvent(new Avis(
                    evenement.getOrganisateurId(),
                    "INSCRIPTION_EVENEMENT",
                    "Inscription",
                    participant.getEmail() + " s'inscrit à « " + evenement.getTitre() + " »."));
        }
    }

    private Evenement exigerOrganisateur(UUID id) {
        Evenement evenement = trouver(id);
        if (!evenement.getOrganisateurId().equals(acteur.courant().getPublicId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul l'organisateur modifie cet événement");
        }
        return evenement;
    }

    /**
     * A14 — export iCal des événements publiés à venir. Même format que
     * l'export des séances : VCALENDAR 2.0, un VEVENT par événement, dates
     * UTC au format basique. Les brouillons (visibles de leur organisateur
     * seul) ne figurent jamais dans le calendrier partagé.
     */
    @Transactional(readOnly = true)
    public String ical() {
        StringBuilder calendrier = new StringBuilder();
        calendrier.append("BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//IPNETVIBES//EVENEMENTS//FR\r\n");
        Instant maintenant = clock.instant();
        for (Evenement evenement : evenements.findByStatutOrderByDebutAsc(StatutEvenement.PUBLIE)) {
            if (!evenement.getFin().isAfter(maintenant)) {
                continue;
            }
            calendrier.append("BEGIN:VEVENT\r\n");
            calendrier.append("UID:").append(evenement.getPublicId()).append("@ipnetvibes\r\n");
            calendrier.append("SUMMARY:").append(evenement.getTitre()).append("\r\n");
            calendrier.append("LOCATION:").append(evenement.getLieu()).append("\r\n");
            calendrier.append("DTSTART:").append(icalUtc(evenement.getDebut())).append("\r\n");
            calendrier.append("DTEND:").append(icalUtc(evenement.getFin())).append("\r\n");
            calendrier.append("DESCRIPTION:").append(evenement.getDescription()).append("\r\n");
            calendrier.append("END:VEVENT\r\n");
        }
        calendrier.append("END:VCALENDAR\r\n");
        return calendrier.toString();
    }

    private static String icalUtc(Instant instant) {
        return instant.truncatedTo(java.time.temporal.ChronoUnit.SECONDS)
                .toString()
                .replace("-", "")
                .replace(":", "");
    }

    private Evenement trouver(UUID id) {
        return evenements.findByPublicId(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "EVENEMENT_INTROUVABLE", "Événement introuvable"));
    }
}
