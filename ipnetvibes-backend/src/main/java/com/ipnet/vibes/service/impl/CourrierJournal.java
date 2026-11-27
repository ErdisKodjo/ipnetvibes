package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.Courrier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "spring.mail", name = "host", havingValue = "absent", matchIfMissing = true)
public class CourrierJournal implements Courrier {

    private static final Logger log = LoggerFactory.getLogger(CourrierJournal.class);

    @Override
    public void envoyer(String destinataire, String sujet, String corps) {
        log.info("Courrier à {} — {} — {}", destinataire, sujet, corps);
    }
}
