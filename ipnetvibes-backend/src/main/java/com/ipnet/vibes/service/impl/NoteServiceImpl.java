package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.NoteService;

import com.ipnet.vibes.entity.Note;
import com.ipnet.vibes.repository.LienParentRepository;
import com.ipnet.vibes.repository.NoteRepository;
import com.ipnet.vibes.repository.RenduRepository;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.PisteAudit;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class NoteServiceImpl implements NoteService {

    private final NoteRepository notes;
    private final RenduRepository rendus;
    private final UtilisateurRepository utilisateurs;
    private final LienParentRepository liens;
    private final AccesCours acces;
    private final ApplicationEventPublisher events;
    private final Clock clock;
    private final PisteAudit audit;

    public NoteServiceImpl(NoteRepository notes, RenduRepository rendus, UtilisateurRepository utilisateurs,
                       LienParentRepository liens, AccesCours acces, ApplicationEventPublisher events, Clock clock, PisteAudit audit) {
        this.notes = notes;
        this.rendus = rendus;
        this.utilisateurs = utilisateurs;
        this.liens = liens;
        this.acces = acces;
        this.events = events;
        this.clock = clock;
        this.audit = audit;
    }

    @Transactional
    public Note saisir(UUID coursId, UUID etudiantId, UUID devoirId, BigDecimal valeur, BigDecimal bareme, String appreciation) {
        var cours = acces.exigerGestion(coursId);
        if (valeur.compareTo(BigDecimal.ZERO) < 0 || valeur.compareTo(bareme) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "NOTE_INVALIDE", "La note doit être comprise dans le barème");
        }
        Note note = notes.save(new Note(coursId, etudiantId, devoirId, valeur, bareme,
                appreciation == null ? "" : appreciation.trim(), clock.instant()));
        return note;
    }

    @Transactional
    public Note publier(UUID noteId) {
        Note note = notes.findByPublicId(noteId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTE_INTROUVABLE", "Note introuvable"));
        var cours = acces.exigerGestion(note.getCoursId());
        note.publier();
        if (note.getDevoirId() != null) {
            rendus.findByDevoirIdAndEtudiantId(note.getDevoirId(), note.getEtudiantId()).ifPresent(rendu -> rendu.corriger());
        }
        Utilisateur etudiant = utilisateurs.findByPublicId(note.getEtudiantId()).orElseThrow();
        events.publishEvent(new EvenementsAcademiques.NotePubliee(note.getPublicId(), etudiant.getEmail(), cours.getNom(), note.getValeur()));
        audit.noter(acces.courant().getPublicId(), "NOTE_PUBLIEE", "NOTE", note.getPublicId().toString());
        return note;
    }

    @Transactional(readOnly = true)
    public List<Note> duCours(UUID coursId, UUID etudiantId) {
        var cours = acces.exigerLecture(coursId);
        Utilisateur utilisateur = acces.courant();
        if (utilisateur.getRole() == RoleUtilisateur.ETUDIANT) {
            return notes.findByCoursIdAndEtudiantIdAndPublieeTrue(coursId, utilisateur.getPublicId());
        }
        if (utilisateur.getRole() == RoleUtilisateur.PARENT) {
            List<UUID> enfants = liens.findByParentId(utilisateur.getPublicId()).stream()
                    .map(lien -> lien.getEtudiantId())
                    .toList();
            if (etudiantId != null && !enfants.contains(etudiantId)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Cet étudiant n'est pas lié à votre compte");
            }
            List<UUID> cibles = etudiantId == null ? enfants : List.of(etudiantId);
            return cibles.stream()
                    .flatMap(id -> notes.findByCoursIdAndEtudiantIdAndPublieeTrue(coursId, id).stream())
                    .toList();
        }
        if (!acces.peutGerer(utilisateur, cours)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Accès refusé");
        }
        if (etudiantId == null) {
            return notes.findByCoursId(coursId);
        }
        return notes.findByCoursId(coursId).stream().filter(note -> note.getEtudiantId().equals(etudiantId)).toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal moyenne(UUID coursId, UUID etudiantId) {
        List<Note> publiees = duCours(coursId, etudiantId).stream().filter(Note::isPubliee).toList();
        if (publiees.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = publiees.stream().map(Note::getValeur).reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(publiees.size()), 2, RoundingMode.HALF_UP);
    }
}
