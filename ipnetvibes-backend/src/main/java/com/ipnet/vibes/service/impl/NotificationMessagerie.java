package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.NotificationService;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationMessagerie {

    private final NotificationService notifications;

    public NotificationMessagerie(NotificationService notifications) {
        this.notifications = notifications;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void messageRecu(SignauxMessagerie.MessageRecu evenement) {
        notifications.aviser(evenement.destinataireId(), "MESSAGE", "Nouveau message", evenement.apercu());
    }
}
