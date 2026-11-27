package com.ipnet.vibes.dto.response;

import com.ipnet.vibes.entity.StatutSignalement;
import com.ipnet.vibes.entity.TypeCible;
import java.time.Instant;
import java.util.UUID;

public record SignalementResponse(UUID publicId, UUID rapporteurId, TypeCible cibleType, UUID cibleId, String motif,
                                  StatutSignalement statut, Instant creeLe) {

}
