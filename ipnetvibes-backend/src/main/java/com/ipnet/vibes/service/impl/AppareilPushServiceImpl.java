package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.AppareilPush;
import com.ipnet.vibes.entity.PreferenceNotification;
import com.ipnet.vibes.repository.AppareilPushRepository;
import com.ipnet.vibes.repository.PreferenceNotificationRepository;
import com.ipnet.vibes.service.interfaces.AppareilPushService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class AppareilPushServiceImpl implements AppareilPushService {

    private final AppareilPushRepository appareils;
    private final PreferenceNotificationRepository preferences;
    private final Acteur acteur;
    private final Clock clock;

    public AppareilPushServiceImpl(AppareilPushRepository appareils, PreferenceNotificationRepository preferences,
                                   Acteur acteur, Clock clock) {
        this.appareils = appareils;
        this.preferences = preferences;
        this.acteur = acteur;
        this.clock = clock;
    }

    @Override
    @Transactional
    public AppareilPush enregistrer(String jeton, String plateforme) {
        UUID utilisateurId = acteur.courant().getPublicId();
        AppareilPush appareil = appareils.findByJeton(jeton)
                .orElseGet(() -> appareils.save(new AppareilPush(utilisateurId, jeton, plateforme, clock.instant())));
        appareil.rattacher(utilisateurId, plateforme, clock.instant());
        activerCanalPush(utilisateurId);
        return appareil;
    }

    @Override
    @Transactional
    public void retirer(String jeton) {
        appareils.deleteByJetonAndUtilisateurId(jeton, acteur.courant().getPublicId());
    }

    private void activerCanalPush(UUID utilisateurId) {
        PreferenceNotification preference = preferences.findByUtilisateurId(utilisateurId)
                .orElseGet(() -> preferences.save(new PreferenceNotification(utilisateurId, true, true, false)));
        preference.remplacer(preference.isEmail(), true, preference.isDigest());
    }
}
