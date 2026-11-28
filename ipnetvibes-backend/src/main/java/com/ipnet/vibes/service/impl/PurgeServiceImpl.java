package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.repository.InvitationRepository;
import com.ipnet.vibes.repository.JetonReinitialisationRepository;
import com.ipnet.vibes.repository.NotificationRepository;
import com.ipnet.vibes.repository.StoryRepository;
import com.ipnet.vibes.service.interfaces.PurgeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Implémentation de la purge nocturne — amélioration A10.
 */
@Service
public class PurgeServiceImpl implements PurgeService {

    private static final Logger journal = LoggerFactory.getLogger(PurgeServiceImpl.class);

    /** Les stories expirées restent visibles 24 h puis sont purgées 48 h après expiration. */
    static final Duration RETENUE_STORIES = Duration.ofHours(48);
    /** Les invitations consommées disparaissent 48 h après usage (délai de contestation). */
    static final Duration RETENUE_INVITATIONS_UTILISEES = Duration.ofHours(48);
    /** Les notifications de plus de 90 jours ne servent plus personne. */
    static final Duration RETENUE_NOTIFICATIONS = Duration.ofDays(90);

    private final StoryRepository stories;
    private final InvitationRepository invitations;
    private final JetonReinitialisationRepository jetons;
    private final NotificationRepository notifications;
    private final Clock horloge;

    public PurgeServiceImpl(StoryRepository stories, InvitationRepository invitations,
                            JetonReinitialisationRepository jetons, NotificationRepository notifications,
                            Clock horloge) {
        this.stories = stories;
        this.invitations = invitations;
        this.jetons = jetons;
        this.notifications = notifications;
        this.horloge = horloge;
    }

    @Override
    @Transactional
    public RapportPurge purger() {
        Instant maintenant = horloge.instant();
        Instant limiteInvitationsUtilisees = maintenant.minus(RETENUE_INVITATIONS_UTILISEES);
        Instant limiteNotifications = maintenant.minus(RETENUE_NOTIFICATIONS);

        // Les invitations expirent 7 jours après émission ; on purge tout ce qui
        // est périmé, utilisé ou non — l'historique d'invitation n'a pas de valeur.
        // Les stories gardent 48 h de marge après expiration avant disparition.
        long storiesSupprimees = stories.deleteByExpireLeBefore(maintenant.minus(RETENUE_STORIES));
        long invitationsExpirees = invitations.deleteByExpireLeBefore(maintenant);
        long invitationsUtilisees = invitations.deleteByUtiliseeLeBefore(limiteInvitationsUtilisees);
        long jetonsSupprimes = jetons.deleteByExpireLeBefore(maintenant);
        long notificationsSupprimees = notifications.deleteByCreeLeBefore(limiteNotifications);

        RapportPurge rapport = new RapportPurge(storiesSupprimees, invitationsExpirees, invitationsUtilisees,
                jetonsSupprimes, notificationsSupprimees);
        journal.info("Purge nocturne : {} enregistrements supprimés (stories {}, invitations expirées {}, "
                        + "invitations utilisées {}, jetons de réinitialisation {}, notifications {})",
                rapport.total(), rapport.stories(), rapport.invitationsExpirées(),
                rapport.invitationsUtilisées(), rapport.jetonsReinitialisation(), rapport.notifications());
        return rapport;
    }
}
