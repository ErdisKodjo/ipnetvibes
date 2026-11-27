package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.JetonsRevoques;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ConditionalOnExpression("'${ipnet.redis.hote:}'.isBlank()")
public class JetonsMemoire implements JetonsRevoques {

    private final Clock clock;
    private final ConcurrentHashMap<String, Instant> jetons = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Instant> comptes = new ConcurrentHashMap<>();

    public JetonsMemoire(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void revoquerJeton(String jti, Duration duree) {
        if (jti != null && !jti.isBlank() && !duree.isNegative() && !duree.isZero()) {
            jetons.put(jti, clock.instant().plus(duree));
        }
    }

    @Override
    public void revoquerCompte(UUID utilisateurId, Instant depuis) {
        comptes.merge(utilisateurId, depuis, (actuel, nouveau) -> actuel.isAfter(nouveau) ? actuel : nouveau);
    }

    @Override
    public boolean refuse(String jti, UUID utilisateurId, Instant emisLe) {
        if (jti != null) {
            Instant fin = jetons.get(jti);
            if (fin != null && fin.isAfter(clock.instant())) {
                return true;
            }
            if (fin != null) {
                jetons.remove(jti);
            }
        }
        Instant depuis = comptes.get(utilisateurId);
        return depuis != null && !emisLe.isAfter(depuis);
    }
}
