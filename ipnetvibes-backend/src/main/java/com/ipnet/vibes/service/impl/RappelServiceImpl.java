package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.NotificationService;

import com.ipnet.vibes.service.interfaces.RappelService;

import com.ipnet.vibes.entity.JourSemaine;
import com.ipnet.vibes.entity.Seance;
import com.ipnet.vibes.repository.DevoirRepository;
import com.ipnet.vibes.repository.InscriptionCoursRepository;
import com.ipnet.vibes.repository.SeanceRepository;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.entity.RappelEnvoye;
import com.ipnet.vibes.repository.RappelEnvoyeRepository;
import com.ipnet.vibes.entity.Evenement;
import com.ipnet.vibes.entity.StatutEvenement;
import com.ipnet.vibes.repository.EvenementRepository;
import com.ipnet.vibes.repository.InscriptionEvenementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class RappelServiceImpl implements RappelService {

    private final DevoirRepository devoirs;
    private final InscriptionCoursRepository inscriptionsCours;
    private final SeanceRepository seances;
    private final UtilisateurRepository utilisateurs;
    private final EvenementRepository evenements;
    private final InscriptionEvenementRepository inscriptionsEvenement;
    private final RappelEnvoyeRepository rappels;
    private final NotificationService notifications;
    private final Clock clock;

    public RappelServiceImpl(DevoirRepository devoirs, InscriptionCoursRepository inscriptionsCours, SeanceRepository seances,
                         UtilisateurRepository utilisateurs, EvenementRepository evenements,
                         InscriptionEvenementRepository inscriptionsEvenement, RappelEnvoyeRepository rappels,
                         NotificationService notifications, Clock clock) {
        this.devoirs = devoirs;
        this.inscriptionsCours = inscriptionsCours;
        this.seances = seances;
        this.utilisateurs = utilisateurs;
        this.evenements = evenements;
        this.inscriptionsEvenement = inscriptionsEvenement;
        this.rappels = rappels;
        this.notifications = notifications;
        this.clock = clock;
    }

    @Transactional
    public void devoirsJourMoinsUn() {
        LocalDate demain = LocalDate.now(clock).plusDays(1);
        Instant debut = demain.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant fin = demain.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        devoirs.findByDateLimiteGreaterThanEqualAndDateLimiteLessThan(debut, fin).forEach(devoir ->
                inscriptionsCours.findByCoursId(devoir.getCoursId()).forEach(inscription ->
                        uneFois("DEVOIR:" + devoir.getPublicId() + ":" + inscription.getEtudiantId(),
                                inscription.getEtudiantId(),
                                "RAPPEL_DEVOIR",
                                "Devoir demain",
                                "« " + devoir.getTitre() + " » est à rendre demain.")));
    }

    @Transactional
    public void seancesDansDixMinutes() {
        LocalDateTime maintenant = LocalDateTime.ofInstant(clock.instant(), ZoneOffset.UTC);
        for (Seance seance : seances.findAll()) {
            LocalDateTime prochain = prochain(seance, maintenant);
            long minutes = ChronoUnit.MINUTES.between(maintenant, prochain);
            if (minutes < 8 || minutes > 12) {
                continue;
            }
            String jour = prochain.toLocalDate().toString();
            for (Utilisateur etudiant : utilisateurs.findByFiliere_PublicId(seance.getFiliereId())) {
                uneFois("SEANCE:" + seance.getPublicId() + ":" + jour + ":" + etudiant.getPublicId(),
                        etudiant.getPublicId(),
                        "RAPPEL_SEANCE",
                        "Séance dans 10 minutes",
                        "Salle " + seance.getSalle() + " à " + seance.getHeureDebut() + ".");
            }
        }
    }

    @Transactional
    public void evenementsJourMoinsUn() {
        LocalDate demain = LocalDate.now(clock).plusDays(1);
        Instant debut = demain.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant fin = demain.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        for (Evenement evenement : evenements.findByStatutAndDebutGreaterThanEqualAndDebutLessThanAndRappelEnvoyeFalse(
                StatutEvenement.PUBLIE, debut, fin)) {
            inscriptionsEvenement.findByEvenementId(evenement.getPublicId()).forEach(inscription ->
                    notifications.aviser(inscription.getParticipantId(), "RAPPEL_EVENEMENT", "Événement demain",
                            "« " + evenement.getTitre() + " » a lieu demain, " + evenement.getLieu() + "."));
            evenement.marquerRappel();
        }
    }

    @Transactional
    public void cloturerEvenementsEchus() {
        evenements.findByStatutAndFinLessThan(StatutEvenement.PUBLIE, clock.instant())
                .forEach(Evenement::terminer);
    }

    private void uneFois(String cle, UUID destinataireId, String type, String titre, String corps) {
        if (rappels.existsByCle(cle)) {
            return;
        }
        rappels.save(new RappelEnvoye(cle));
        notifications.aviser(destinataireId, type, titre, corps);
    }

    private LocalDateTime prochain(Seance seance, LocalDateTime maintenant) {
        DayOfWeek voulu = jourJava(seance.getJour());
        int delta = (voulu.getValue() - maintenant.getDayOfWeek().getValue() + 7) % 7;
        LocalDateTime candidat = LocalDateTime.of(maintenant.toLocalDate().plusDays(delta), seance.getHeureDebut());
        if (!candidat.isAfter(maintenant)) {
            candidat = candidat.plusWeeks(1);
        }
        return candidat;
    }

    private DayOfWeek jourJava(JourSemaine jour) {
        return switch (jour) {
            case LUNDI -> DayOfWeek.MONDAY;
            case MARDI -> DayOfWeek.TUESDAY;
            case MERCREDI -> DayOfWeek.WEDNESDAY;
            case JEUDI -> DayOfWeek.THURSDAY;
            case VENDREDI -> DayOfWeek.FRIDAY;
            case SAMEDI -> DayOfWeek.SATURDAY;
            case DIMANCHE -> DayOfWeek.SUNDAY;
        };
    }
}
