package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Seance;
import com.ipnet.vibes.dto.response.SeanceResponse;

public final class SeanceMapper {

    private SeanceMapper() {
    }

    public static SeanceResponse from(Seance seance) {
        return new SeanceResponse(seance.getPublicId(), seance.getSalle(), seance.getJour(), seance.getHeureDebut(), seance.getHeureFin());
    }
}
