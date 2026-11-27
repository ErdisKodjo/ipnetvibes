package com.ipnet.vibes.service.interfaces;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public interface JetonsRevoques {

    void revoquerJeton(String jti, Duration duree);

    void revoquerCompte(UUID utilisateurId, Instant depuis);

    boolean refuse(String jti, UUID utilisateurId, Instant emisLe);
}
