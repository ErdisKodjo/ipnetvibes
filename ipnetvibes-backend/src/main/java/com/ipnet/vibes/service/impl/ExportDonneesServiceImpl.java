package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.dto.response.BadgeResponse;
import com.ipnet.vibes.dto.response.ExportDonneesResponse;
import com.ipnet.vibes.dto.response.ProfilResponse;
import com.ipnet.vibes.entity.PreferenceNotification;
import com.ipnet.vibes.repository.BadgeObtenuRepository;
import com.ipnet.vibes.repository.BadgeRepository;
import com.ipnet.vibes.repository.CoursRepository;
import com.ipnet.vibes.repository.MessageRepository;
import com.ipnet.vibes.repository.NoteRepository;
import com.ipnet.vibes.repository.PreferenceNotificationRepository;
import com.ipnet.vibes.repository.PublicationRepository;
import com.ipnet.vibes.service.interfaces.ExportDonneesService;
import com.ipnet.vibes.service.interfaces.ProfilService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExportDonneesServiceImpl implements ExportDonneesService {

    private final ProfilService profils;
    private final PreferenceNotificationRepository preferences;
    private final PublicationRepository publications;
    private final MessageRepository messages;
    private final NoteRepository notes;
    private final CoursRepository cours;
    private final BadgeObtenuRepository obtenus;
    private final BadgeRepository badges;

    public ExportDonneesServiceImpl(ProfilService profils, PreferenceNotificationRepository preferences,
                                    PublicationRepository publications, MessageRepository messages, NoteRepository notes,
                                    CoursRepository cours, BadgeObtenuRepository obtenus, BadgeRepository badges) {
        this.profils = profils;
        this.preferences = preferences;
        this.publications = publications;
        this.messages = messages;
        this.notes = notes;
        this.cours = cours;
        this.obtenus = obtenus;
        this.badges = badges;
    }

    @Transactional(readOnly = true)
    public ExportDonneesResponse courant() {
        ProfilService.Profil profil = profils.courant();
        PreferenceNotification preference = preferences.findByUtilisateurId(profil.publicId()).orElse(null);
        ExportDonneesResponse.Preferences canaux = preference == null
                ? new ExportDonneesResponse.Preferences(true, false, false)
                : new ExportDonneesResponse.Preferences(preference.isEmail(), preference.isPush(), preference.isDigest());
        List<ExportDonneesResponse.Publication> textes = publications.findByAuteurIdOrderByCreeLeAsc(profil.publicId()).stream()
                .map(publication -> new ExportDonneesResponse.Publication(publication.getContenu(), publication.getCreeLe()))
                .toList();
        List<ExportDonneesResponse.Message> envois = messages.findByAuteurIdOrderByEnvoyeLeAsc(profil.publicId()).stream()
                .map(message -> new ExportDonneesResponse.Message(message.getTexte(), message.getNomFichier(), message.getEnvoyeLe()))
                .toList();
        List<ExportDonneesResponse.Note> resultats = notes.findByEtudiantIdAndPublieeTrue(profil.publicId()).stream()
                .map(note -> {
                    String nomCours = cours.findByPublicId(note.getCoursId()).map(item -> item.getNom()).orElse("");
                    return new ExportDonneesResponse.Note(nomCours, note.getValeur(), note.getBareme(), note.getAppreciation());
                })
                .toList();
        List<BadgeResponse> decor = obtenus.findByUtilisateurId(profil.publicId()).stream()
                .map(obtenu -> badges.findByPublicId(obtenu.getBadgeId()).orElse(null))
                .filter(badge -> badge != null)
                .map(badge -> new BadgeResponse(badge.getPublicId(), badge.getNom(), badge.getDescription()))
                .toList();
        return new ExportDonneesResponse(
                new ProfilResponse(profil.publicId(), profil.email(), profil.nom(), profil.prenom(), profil.role(), profil.filiereId()),
                canaux, textes, envois, resultats, decor);
    }
}
