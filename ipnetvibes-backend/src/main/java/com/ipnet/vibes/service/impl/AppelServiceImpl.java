package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Absence;
import com.ipnet.vibes.entity.InscriptionCours;
import com.ipnet.vibes.entity.JourSemaine;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Seance;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.AbsenceRepository;
import com.ipnet.vibes.repository.InscriptionCoursRepository;
import com.ipnet.vibes.repository.SeanceRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.AppelService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AppelServiceImpl implements AppelService {

    private final SeanceRepository seances;
    private final InscriptionCoursRepository inscriptions;
    private final UtilisateurRepository utilisateurs;
    private final AbsenceRepository absences;
    private final AccesCours acces;

    public AppelServiceImpl(SeanceRepository seances, InscriptionCoursRepository inscriptions,
                            UtilisateurRepository utilisateurs, AbsenceRepository absences, AccesCours acces) {
        this.seances = seances;
        this.inscriptions = inscriptions;
        this.utilisateurs = utilisateurs;
        this.absences = absences;
        this.acces = acces;
    }

    @Transactional(readOnly = true)
    public List<Ligne> consulter(UUID seanceId, LocalDate jour) {
        Seance seance = seance(seanceId, jour);
        Utilisateur acteur = acces.courant();
        List<Ligne> lignes = lignes(seance, jour);
        if (acteur.getRole() == RoleUtilisateur.ETUDIANT) {
            if (lignes.stream().noneMatch(ligne -> ligne.etudiantId().equals(acteur.getPublicId()))) {
                throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Vous n'êtes pas inscrit à ce cours");
            }
            return lignes.stream().filter(ligne -> ligne.etudiantId().equals(acteur.getPublicId())).toList();
        }
        if (!acces.peutGerer(acteur, acces.lire(seance.getCoursId()))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul l'enseignant du cours fait l'appel");
        }
        return lignes;
    }

    @Transactional
    public List<Ligne> enregistrer(UUID seanceId, LocalDate jour, List<Saisie> saisies) {
        Seance seance = seance(seanceId, jour);
        acces.exigerGestion(seance.getCoursId());
        Set<UUID> inscrits = inscriptions.findByCoursId(seance.getCoursId()).stream()
                .map(InscriptionCours::getEtudiantId)
                .collect(Collectors.toSet());
        Set<UUID> vus = new HashSet<>();
        for (Saisie saisie : saisies) {
            if (!vus.add(saisie.etudiantId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "APPEL_DOUBLON", "Un étudiant ne figure qu'une fois dans l'appel");
            }
            if (!inscrits.contains(saisie.etudiantId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "ETUDIANT_HORS_COURS", "Cet étudiant n'est pas inscrit au cours");
            }
            Absence absence = absences.findBySeanceIdAndEtudiantIdAndJour(seanceId, saisie.etudiantId(), jour)
                    .orElseGet(() -> absences.save(new Absence(seanceId, saisie.etudiantId(), jour, saisie.present())));
            absence.marquer(saisie.present());
        }
        return lignes(seance, jour);
    }

    private List<Ligne> lignes(Seance seance, LocalDate jour) {
        Map<UUID, Absence> parEtudiant = absences.findBySeanceIdAndJour(seance.getPublicId(), jour).stream()
                .collect(Collectors.toMap(Absence::getEtudiantId, Function.identity()));
        return inscriptions.findByCoursId(seance.getCoursId()).stream()
                .map(inscription -> utilisateurs.findByPublicId(inscription.getEtudiantId()).orElse(null))
                .filter(etudiant -> etudiant != null && etudiant.getRole() == RoleUtilisateur.ETUDIANT)
                .sorted(Comparator.comparing(Utilisateur::getNom).thenComparing(Utilisateur::getPrenom))
                .map(etudiant -> {
                    Absence absence = parEtudiant.get(etudiant.getPublicId());
                    if (absence == null) {
                        return new Ligne(null, etudiant.getPublicId(), etudiant.getNom(), etudiant.getPrenom(), true, false, jour);
                    }
                    return new Ligne(absence.getPublicId(), etudiant.getPublicId(), etudiant.getNom(), etudiant.getPrenom(),
                            absence.isPresent(), true, jour);
                })
                .toList();
    }

    private Seance seance(UUID seanceId, LocalDate jour) {
        Seance seance = seances.findByPublicId(seanceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SEANCE_INTROUVABLE", "Séance introuvable"));
        if (seance.getJour() != jourDe(jour)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "JOUR_SEANCE", "Cette séance n'a pas lieu ce jour-là");
        }
        return seance;
    }

    private JourSemaine jourDe(LocalDate jour) {
        DayOfWeek jourSemaine = jour.getDayOfWeek();
        return switch (jourSemaine) {
            case MONDAY -> JourSemaine.LUNDI;
            case TUESDAY -> JourSemaine.MARDI;
            case WEDNESDAY -> JourSemaine.MERCREDI;
            case THURSDAY -> JourSemaine.JEUDI;
            case FRIDAY -> JourSemaine.VENDREDI;
            case SATURDAY -> JourSemaine.SAMEDI;
            case SUNDAY -> JourSemaine.DIMANCHE;
        };
    }
}
