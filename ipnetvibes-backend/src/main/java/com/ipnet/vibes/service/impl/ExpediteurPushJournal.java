package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.AppareilPush;
import com.ipnet.vibes.repository.AppareilPushRepository;
import com.ipnet.vibes.service.interfaces.ExpediteurPush;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@ConditionalOnExpression("'${ipnet.fcm.credentials:}'.isBlank()")
public class ExpediteurPushJournal implements ExpediteurPush {

    private static final Logger log = LoggerFactory.getLogger(ExpediteurPushJournal.class);

    private final AppareilPushRepository appareils;

    public ExpediteurPushJournal(AppareilPushRepository appareils) {
        this.appareils = appareils;
    }

    @Override
    public void envoyer(UUID destinataireId, String type, String titre, String corps) {
        List<AppareilPush> cibles = appareils.findByUtilisateurId(destinataireId);
        log.info("Push à {} — {} — {} — {} ({} appareil(s))", destinataireId, type, titre, corps, cibles.size());
    }
}
