package com.ipnet.vibes.dto.response;

import com.ipnet.vibes.entity.JourSemaine;
import java.time.LocalTime;
import java.util.UUID;

public record SeanceResponse(UUID publicId, String salle, JourSemaine jour, LocalTime heureDebut, LocalTime heureFin) {

}
