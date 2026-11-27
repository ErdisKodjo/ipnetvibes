package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.CacheLectures;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
@ConditionalOnExpression("'${ipnet.redis.hote:}'.isBlank()")
public class CacheMemoire implements CacheLectures {

    private final Clock clock;
    private final ConcurrentHashMap<String, Entree> entrees = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> versions = new ConcurrentHashMap<>();

    public CacheMemoire(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void memoriser(String cle, String valeur, Duration duree) {
        entrees.put(cle, new Entree(valeur, clock.instant().plus(duree)));
    }

    @Override
    public Optional<String> lire(String cle) {
        Entree entree = entrees.get(cle);
        if (entree == null || !entree.expireLe.isAfter(clock.instant())) {
            entrees.remove(cle);
            return Optional.empty();
        }
        return Optional.of(entree.valeur);
    }

    @Override
    public long version(String espace) {
        return versions.computeIfAbsent(espace, cle -> new AtomicLong()).get();
    }

    @Override
    public void invalider(String espace) {
        versions.computeIfAbsent(espace, cle -> new AtomicLong()).incrementAndGet();
    }

    private record Entree(String valeur, Instant expireLe) {
    }
}
