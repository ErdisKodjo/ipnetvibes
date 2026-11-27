package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Evenement;
import com.ipnet.vibes.dto.response.EvenementResponse;

public final class EvenementMapper {

    private EvenementMapper() {
    }

    public static EvenementResponse from(Evenement evenement) {
        return new EvenementResponse(evenement.getPublicId(), evenement.getTitre(), evenement.getLieu(),
                evenement.getDebut(), evenement.getFin(), evenement.getCapacite(), evenement.getStatut());
    }
}
