package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.NotificationService;

import com.ipnet.vibes.service.interfaces.ExpediteurPush;

import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.entity.LigneDigest;
import com.ipnet.vibes.entity.Notification;
import com.ipnet.vibes.entity.PreferenceNotification;
import com.ipnet.vibes.repository.LigneDigestRepository;
import com.ipnet.vibes.repository.NotificationRepository;
import com.ipnet.vibes.repository.PreferenceNotificationRepository;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.service.interfaces.Courrier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notifications;
    private final PreferenceNotificationRepository preferences;
    private final LigneDigestRepository digests;
    private final UtilisateurRepository utilisateurs;
    private final Courrier courrier;
    private final ExpediteurPush push;
    private final Acteur acteur;
    private final BusNotifications bus;
    private final Clock clock;

    public NotificationServiceImpl(NotificationRepository notifications, PreferenceNotificationRepository preferences,
                               LigneDigestRepository digests, UtilisateurRepository utilisateurs, Courrier courrier,
                               ExpediteurPush push, Acteur acteur, BusNotifications bus, Clock clock) {
        this.notifications = notifications;
        this.preferences = preferences;
        this.digests = digests;
        this.utilisateurs = utilisateurs;
        this.courrier = courrier;
        this.push = push;
        this.acteur = acteur;
        this.bus = bus;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aviser(UUID destinataireId, String type, String titre, String corps) {
        Utilisateur destinataire = utilisateurs.findByPublicId(destinataireId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DESTINATAIRE_INCONNU", "Destinataire introuvable"));
        Notification notification = notifications.save(new Notification(destinataireId, type, titre, corps, clock.instant()));
        bus.diffuser(new BusNotifications.Signal(destinataireId, notification.getPublicId(), type, titre, corps, notification.getCreeLe()));
        PreferenceNotification preference = preferences.findByUtilisateurId(destinataireId).orElse(null);
        boolean email = preference == null || preference.isEmail();
        boolean digest = preference != null && preference.isDigest();
        boolean canalPush = preference != null && preference.isPush();
        if (email && digest) {
            digests.save(new LigneDigest(destinataireId, titre, corps, clock.instant()));
        } else if (email) {
            courrier.envoyer(destinataire.getEmail(), titre, corps);
        }
        if (canalPush) {
            push.envoyer(destinataireId, type, titre, corps);
        }
    }

    @Transactional(readOnly = true)
    public Page<Notification> miennes(int page, int taille) {
        return notifications.findByDestinataireId(
                acteur.courant().getPublicId(),
                PageRequest.of(page, taille, Sort.by(Sort.Direction.DESC, "creeLe")));
    }

    @Transactional
    public Notification lire(UUID id) {
        Notification notification = notifications.findByPublicId(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTIFICATION_INTROUVABLE", "Notification introuvable"));
        if (!notification.getDestinataireId().equals(acteur.courant().getPublicId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Cette notification ne vous est pas destinée");
        }
        notification.marquerLue();
        return notification;
    }

    @Transactional(readOnly = true)
    public NotificationService.PreferenceVue preferences() {
        return preferences.findByUtilisateurId(acteur.courant().getPublicId())
                .map(preference -> new NotificationService.PreferenceVue(preference.isEmail(), preference.isPush(), preference.isDigest()))
                .orElse(new NotificationService.PreferenceVue(true, false, false));
    }

    @Transactional
    public NotificationService.PreferenceVue enregistrerPreferences(boolean email, boolean push, boolean digest) {
        UUID id = acteur.courant().getPublicId();
        PreferenceNotification preference = preferences.findByUtilisateurId(id)
                .orElseGet(() -> preferences.save(new PreferenceNotification(id, email, push, digest)));
        preference.remplacer(email, push, digest);
        return new NotificationService.PreferenceVue(email, push, digest);
    }

}
