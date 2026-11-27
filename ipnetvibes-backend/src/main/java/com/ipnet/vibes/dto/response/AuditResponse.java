package com.ipnet.vibes.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AuditResponse(UUID acteurId, String action, String entite, String reference, String ip, Instant dateAction) {

}
