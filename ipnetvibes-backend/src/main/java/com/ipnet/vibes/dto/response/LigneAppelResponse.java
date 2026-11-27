package com.ipnet.vibes.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record LigneAppelResponse(UUID publicId, UUID etudiantId, String nom, String prenom, boolean present, boolean saisi,
                                 LocalDate jour) {
}
