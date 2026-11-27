package com.ipnet.vibes.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record NoteResponse(UUID publicId, UUID etudiantId, BigDecimal valeur, BigDecimal bareme, boolean publiee, String appreciation) {

}
