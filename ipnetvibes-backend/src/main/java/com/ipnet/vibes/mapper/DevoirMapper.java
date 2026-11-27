package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.StatutRendu;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import com.ipnet.vibes.dto.response.DevoirResponse;

public final class DevoirMapper {

    private DevoirMapper() {
    }

    public static DevoirResponse from(UUID id, String titre, String consigne, Instant dateLimite, BigDecimal bareme, boolean autoriseRetard) {
        return new DevoirResponse(id, titre, consigne, dateLimite, bareme, autoriseRetard, StatutRendu.A_RENDRE, null);
    }
}
