package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.ExpediteurPush;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ExpediteurPushJournal implements ExpediteurPush {

    private static final Logger log = LoggerFactory.getLogger(ExpediteurPushJournal.class);

    @Override
    public void envoyer(UUID destinataireId, String titre, String corps) {
        log.info("Push à {} — {} — {}", destinataireId, titre, corps);
    }
}
