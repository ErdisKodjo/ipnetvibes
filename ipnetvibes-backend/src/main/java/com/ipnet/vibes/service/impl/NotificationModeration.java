package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.NotificationService;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationModeration {

    private final NotificationService notifications;

    public NotificationModeration(NotificationService notifications) {
        this.notifications = notifications;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void contenuSignale(EvenementsModeration.ContenuSignale evenement) {
        notifications.aviser(evenement.auteurId(), "SIGNALEMENT", "Contenu signalé",
                "Un de vos contenus a été signalé.");
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sanction(EvenementsModeration.SanctionAppliquee evenement) {
        notifications.aviser(evenement.auteurId(), "SANCTION", "Sanction",
                "Une sanction " + evenement.type() + " a été appliquée à votre compte ou à un contenu.");
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void annonce(EvenementsModeration.AnnonceDiffusee evenement) {
        notifications.aviser(evenement.destinataireId(), "ANNONCE", evenement.titre(), evenement.message());
    }
}
