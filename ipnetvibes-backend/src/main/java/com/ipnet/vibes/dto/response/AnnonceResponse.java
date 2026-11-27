package com.ipnet.vibes.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AnnonceResponse(UUID publicId, String titre, String message, boolean prioritaire, Instant creeLe) {

}
