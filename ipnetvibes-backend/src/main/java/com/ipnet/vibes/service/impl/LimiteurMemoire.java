package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.LimiteurDebit;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ConditionalOnExpression("'${ipnet.redis.hote:}'.isBlank()")
public class LimiteurMemoire implements LimiteurDebit {

    private final Clock clock;
    private final ConcurrentHashMap<String, Deque<Long>> fenetres = new ConcurrentHashMap<>();

    public LimiteurMemoire(Clock clock) {
        this.clock = clock;
    }

    @Override
    public boolean autoriser(String cle, int maximum, Duration fenetre) {
        long maintenant = clock.millis();
        long seuil = maintenant - fenetre.toMillis();
        Deque<Long> marques = fenetres.computeIfAbsent(cle, ignore -> new ArrayDeque<>());
        synchronized (marques) {
            while (!marques.isEmpty() && marques.peekFirst() <= seuil) {
                marques.removeFirst();
            }
            if (marques.size() >= maximum) {
                return false;
            }
            marques.addLast(maintenant);
            return true;
        }
    }
}
