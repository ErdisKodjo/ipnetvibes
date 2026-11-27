package com.ipnet.vibes.service.impl;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.Notification;
import com.ipnet.vibes.config.IpnetProperties;
import com.ipnet.vibes.entity.AppareilPush;
import com.ipnet.vibes.repository.AppareilPushRepository;
import com.ipnet.vibes.service.interfaces.ExpediteurPush;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Component
@ConditionalOnExpression("!'${ipnet.fcm.credentials:}'.isBlank()")
public class ExpediteurPushFcm implements ExpediteurPush {

    private static final Logger log = LoggerFactory.getLogger(ExpediteurPushFcm.class);

    private final AppareilPushRepository appareils;
    private final IpnetProperties properties;

    public ExpediteurPushFcm(AppareilPushRepository appareils, IpnetProperties properties) {
        this.appareils = appareils;
        this.properties = properties;
    }

    @PostConstruct
    void demarrerFirebase() throws IOException {
        if (!FirebaseApp.getApps().isEmpty()) {
            return;
        }
        Path chemin = Path.of(properties.fcm().credentials());
        try (InputStream flux = Files.newInputStream(chemin)) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(flux))
                    .build();
            FirebaseApp.initializeApp(options);
        }
        log.info("Firebase Messaging initialisé depuis {}", chemin);
    }

    @Override
    public void envoyer(UUID destinataireId, String type, String titre, String corps) {
        List<AppareilPush> cibles = appareils.findByUtilisateurId(destinataireId);
        if (cibles.isEmpty()) {
            log.debug("Aucun appareil push pour {}", destinataireId);
            return;
        }
        for (AppareilPush appareil : cibles) {
            Message message = Message.builder()
                    .setToken(appareil.getJeton())
                    .setNotification(Notification.builder().setTitle(titre).setBody(corps).build())
                    .putData("type", type == null ? "" : type)
                    .putData("titre", titre == null ? "" : titre)
                    .putData("corps", corps == null ? "" : corps)
                    .build();
            try {
                FirebaseMessaging.getInstance().send(message);
            } catch (FirebaseMessagingException erreur) {
                if (jetonInvalide(erreur)) {
                    log.info("Jeton push invalidé, retrait de {}", appareil.getPublicId());
                    appareils.delete(appareil);
                } else {
                    log.warn("Échec push FCM vers {} : {}", appareil.getPublicId(), erreur.getMessage());
                }
            }
        }
    }

    private static boolean jetonInvalide(FirebaseMessagingException erreur) {
        MessagingErrorCode code = erreur.getMessagingErrorCode();
        return code == MessagingErrorCode.UNREGISTERED || code == MessagingErrorCode.INVALID_ARGUMENT;
    }
}
