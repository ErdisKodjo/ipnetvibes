package com.ipnet.vibes.dto.response;

import com.ipnet.vibes.entity.StatutRendu;
import java.time.Instant;
import java.util.UUID;

public record RenduResponse(UUID publicId, StatutRendu statut, Instant horodatage) {
}
