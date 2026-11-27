package com.ipnet.vibes.dto.response;

import com.ipnet.vibes.entity.StatutRendu;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DevoirResponse(UUID publicId, String titre, String consigne, Instant dateLimite, BigDecimal bareme,
                             boolean autoriseRetard, StatutRendu statut, Instant horodatage) {

}
