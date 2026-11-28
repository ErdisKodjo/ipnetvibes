package com.ipnet.vibes.shared;

import com.ipnet.vibes.entity.Invitation;
import com.ipnet.vibes.entity.JetonReinitialisation;
import com.ipnet.vibes.entity.Notification;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Story;
import com.ipnet.vibes.repository.InvitationRepository;
import com.ipnet.vibes.repository.JetonReinitialisationRepository;
import com.ipnet.vibes.repository.NotificationRepository;
import com.ipnet.vibes.repository.StoryRepository;
import com.ipnet.vibes.service.interfaces.PurgeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A10 — purge nocturne : les stories expirées depuis plus de 48 h, les
 * invitations et jetons de réinitialisation expirés, et les notifications de
 * plus de 90 jours disparaissent ; ce qui est encore valide reste en place.
 */
@SpringBootTest
@ActiveProfiles("test")
class PurgeIntegrationTest {

    @Autowired
    PurgeService purge;

    @Autowired
    StoryRepository stories;

    @Autowired
    InvitationRepository invitations;

    @Autowired
    JetonReinitialisationRepository jetons;

    @Autowired
    NotificationRepository notifications;

    @Autowired
    Clock horloge;

    @Test
    void purgeLesExpireesEtGardeLesValides() {
        Instant maintenant = horloge.instant();
        UUID auteur = UUID.randomUUID();

        // Story expirée depuis 3 jours (purgée) et story encore visible (gardée,
        // même expirée depuis moins de 48 h).
        stories.save(new Story(auteur, "périmée", maintenant.minus(Duration.ofHours(72))));
        stories.save(new Story(auteur, "encore-là", maintenant.minus(Duration.ofHours(12))));

        // Invitation expirée, invitation consommée il y a 3 jours, invitation valide.
        invitations.save(new Invitation("expiree@ipnet.local", RoleUtilisateur.ETUDIANT, "hash-1",
                null, null, maintenant.minus(Duration.ofDays(8)), maintenant.minus(Duration.ofDays(1))));
        invitations.save(new Invitation("utilisee@ipnet.local", RoleUtilisateur.ETUDIANT, "hash-2",
                null, null, maintenant.minus(Duration.ofDays(10)), maintenant.plus(Duration.ofDays(7))));
        Invitation utilisee = invitations.findAll().stream()
                .filter(i -> "utilisee@ipnet.local".equals(i.getEmail())).findFirst().orElseThrow();
        utilisee.marquerUtilisee(maintenant.minus(Duration.ofHours(72)));
        invitations.save(utilisee);
        invitations.save(new Invitation("valide@ipnet.local", RoleUtilisateur.ETUDIANT, "hash-3",
                null, null, maintenant, maintenant.plus(Duration.ofDays(7))));

        // Jeton de réinitialisation expiré (purgé).
        jetons.save(new JetonReinitialisation(UUID.randomUUID(), "hash-jeton", maintenant.minus(Duration.ofHours(2))));

        // Notification de 100 jours (purgée) et notification récente (gardée).
        notifications.save(new Notification(auteur, "INFO", "Ancienne", "il y a longtemps",
                maintenant.minus(Duration.ofDays(100))));
        notifications.save(new Notification(auteur, "INFO", "Récente", "hier",
                maintenant.minus(Duration.ofHours(24))));

        PurgeService.RapportPurge rapport = purge.purger();

        assertThat(rapport.stories()).isEqualTo(1);
        assertThat(rapport.invitationsExpirées()).isEqualTo(1);
        assertThat(rapport.invitationsUtilisées()).isEqualTo(1);
        assertThat(rapport.jetonsReinitialisation()).isEqualTo(1);
        assertThat(rapport.notifications()).isEqualTo(1);
        assertThat(rapport.total()).isEqualTo(5);

        assertThat(stories.findAll()).hasSize(1);
        assertThat(invitations.findAll()).hasSize(1);
        assertThat(jetons.count()).isZero();
        assertThat(notifications.findAll()).hasSize(1);
    }
}
