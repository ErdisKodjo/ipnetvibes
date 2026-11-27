package com.ipnet.vibes.dto.response;

import com.ipnet.vibes.entity.StatutEvenement;
import java.time.Instant;
import java.util.UUID;

public record EvenementResponse(UUID publicId, String titre, String lieu, Instant debut, Instant fin, int capacite, StatutEvenement statut) {

}
