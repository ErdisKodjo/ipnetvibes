package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.DigestService;
import com.ipnet.vibes.service.interfaces.PurgeService;
import com.ipnet.vibes.service.interfaces.RappelService;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@Profile("!test")
public class Planificateur {

    private final RappelService rappels;
    private final DigestService digest;
    private final PurgeService purge;

    public Planificateur(RappelService rappels, DigestService digest, PurgeService purge) {
        this.rappels = rappels;
        this.digest = digest;
        this.purge = purge;
    }

    @Scheduled(cron = "0 0 7 * * *")
    public void matin() {
        rappels.devoirsJourMoinsUn();
        rappels.evenementsJourMoinsUn();
        rappels.cloturerEvenementsEchus();
    }

    @Scheduled(cron = "0 * * * * *")
    public void seances() {
        rappels.seancesDansDixMinutes();
    }

    @Scheduled(cron = "0 0 18 * * *")
    public void soir() {
        digest.envoyer();
    }

    /**
     * Purge nocturne — amélioration A10 : stories expirées depuis plus de 48 h,
     * invitations et jetons de réinitialisation expirés, notifications anciennes.
     * Passe à 3 h du matin, hors des heures de consultation.
     */
    @Scheduled(cron = "0 0 3 * * *")
    public void nocturne() {
        purge.purger();
    }
}
