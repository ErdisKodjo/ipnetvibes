package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.DigestService;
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

    public Planificateur(RappelService rappels, DigestService digest) {
        this.rappels = rappels;
        this.digest = digest;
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
}
