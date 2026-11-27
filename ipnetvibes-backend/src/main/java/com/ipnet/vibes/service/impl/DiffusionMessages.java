package com.ipnet.vibes.service.impl;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class DiffusionMessages {

    private final BusMessages bus;

    public DiffusionMessages(BusMessages bus) {
        this.bus = bus;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void diffuser(SignauxMessagerie.TempsReel signal) {
        bus.diffuser(signal);
    }
}
