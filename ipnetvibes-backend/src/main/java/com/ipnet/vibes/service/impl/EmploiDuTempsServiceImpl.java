package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.EmploiDuTempsService;

import com.ipnet.vibes.entity.JourSemaine;
import com.ipnet.vibes.entity.Seance;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.ipnet.vibes.repository.LienParentRepository;
import com.ipnet.vibes.repository.SeanceRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.repository.FiliereRepository;
import com.ipnet.vibes.service.interfaces.CacheLectures;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class EmploiDuTempsServiceImpl implements EmploiDuTempsService {

    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HHmmss");

    private final SeanceRepository seances;
    private final FiliereRepository filieres;
    private final LienParentRepository liens;
    private final UtilisateurRepository utilisateurs;
    private final AccesCours acces;
    private final CacheLectures cache;
    private final ObjectMapper json;

    public EmploiDuTempsServiceImpl(SeanceRepository seances, FiliereRepository filieres, LienParentRepository liens,
                                UtilisateurRepository utilisateurs, AccesCours acces, CacheLectures cache, ObjectMapper json) {
        this.seances = seances;
        this.filieres = filieres;
        this.liens = liens;
        this.utilisateurs = utilisateurs;
        this.acces = acces;
        this.cache = cache;
        this.json = json;
    }

    @Transactional
    public Seance planifier(UUID filiereId, UUID coursId, String salle, JourSemaine jour, LocalTime debut, LocalTime fin) {
        var cours = acces.exigerGestion(coursId);
        if (!cours.getFiliereId().equals(filiereId) || !filieres.existsByPublicId(filiereId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FILIERE_INCONNUE", "La séance doit porter sur la filière du cours");
        }
        if (!fin.isAfter(debut)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "HORAIRE_INVALIDE", "L'heure de fin suit l'heure de début");
        }
        Seance seance = seances.save(new Seance(filiereId, coursId, cours.getEnseignantId(), salle.trim(), jour, debut, fin));
        cache.invalider("edt:" + filiereId);
        return seance;
    }

    @Transactional(readOnly = true)
    public List<Seance> deLaFiliere(UUID filiereId) {
        var utilisateur = acces.courant();
        if (utilisateur.getRole() == RoleUtilisateur.ETUDIANT
                && (utilisateur.getFiliere() == null || !filiereId.equals(utilisateur.getFiliere().getPublicId()))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Emploi du temps d'une autre filière");
        }
        if (utilisateur.getRole() == RoleUtilisateur.PARENT && !enfantDeLaFiliere(utilisateur.getPublicId(), filiereId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Emploi du temps d'une autre filière");
        }
        String espace = "edt:" + filiereId;
        String cle = espace + ":" + cache.version(espace);
        var garde = cache.lire(cle);
        if (garde.isPresent()) {
            try {
                List<LigneSeance> lignes = json.readValue(garde.get(), new TypeReference<>() {});
                return lignes.stream().map(LigneSeance::seance).toList();
            } catch (Exception ignore) {
                cache.invalider(espace);
            }
        }
        List<Seance> resultat = seances.findByFiliereIdOrderByJourAscHeureDebutAsc(filiereId);
        try {
            cache.memoriser(cle, json.writeValueAsString(resultat.stream().map(LigneSeance::depuis).toList()), Duration.ofMinutes(2));
        } catch (Exception ignore) {
            cache.invalider(espace);
        }
        return resultat;
    }

    public record LigneSeance(UUID publicId, UUID filiereId, UUID coursId, UUID enseignantId, String salle,
                              JourSemaine jour, LocalTime heureDebut, LocalTime heureFin) {
        static LigneSeance depuis(Seance seance) {
            return new LigneSeance(seance.getPublicId(), seance.getFiliereId(), seance.getCoursId(), seance.getEnseignantId(),
                    seance.getSalle(), seance.getJour(), seance.getHeureDebut(), seance.getHeureFin());
        }

        Seance seance() {
            Seance copie = new Seance(filiereId, coursId, enseignantId, salle, jour, heureDebut, heureFin);
            copie.definirPublicId(publicId);
            return copie;
        }
    }

    private boolean enfantDeLaFiliere(UUID parentId, UUID filiereId) {
        return liens.findByParentId(parentId).stream()
                .map(lien -> utilisateurs.findByPublicId(lien.getEtudiantId()).orElse(null))
                .anyMatch(etudiant -> etudiant != null && etudiant.getFiliere() != null
                        && filiereId.equals(etudiant.getFiliere().getPublicId()));
    }

    @Transactional(readOnly = true)
    public String ical(UUID filiereId) {
        StringBuilder calendrier = new StringBuilder();
        calendrier.append("BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//IPNETVIBES//EDT//FR\r\n");
        LocalDate ancre = LocalDate.now().with(DayOfWeek.MONDAY);
        for (Seance seance : deLaFiliere(filiereId)) {
            LocalDate jour = ancre.plusDays(seance.getJour().ordinal());
            String debut = jour.format(DateTimeFormatter.BASIC_ISO_DATE) + "T" + seance.getHeureDebut().format(HEURE);
            String fin = jour.format(DateTimeFormatter.BASIC_ISO_DATE) + "T" + seance.getHeureFin().format(HEURE);
            calendrier.append("BEGIN:VEVENT\r\n");
            calendrier.append("UID:").append(seance.getPublicId()).append("@ipnetvibes\r\n");
            calendrier.append("SUMMARY:").append(seance.getSalle()).append("\r\n");
            calendrier.append("DTSTART:").append(debut).append("\r\n");
            calendrier.append("DTEND:").append(fin).append("\r\n");
            calendrier.append("RRULE:FREQ=WEEKLY\r\n");
            calendrier.append("END:VEVENT\r\n");
        }
        calendrier.append("END:VCALENDAR\r\n");
        return calendrier.toString();
    }
}
