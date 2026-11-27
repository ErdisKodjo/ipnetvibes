package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Filiere;
import com.ipnet.vibes.dto.response.FiliereResponse;

public final class FiliereMapper {

    private FiliereMapper() {
    }

    public static FiliereResponse from(Filiere filiere) {
        return new FiliereResponse(filiere.getPublicId(), filiere.getNom(), filiere.getNiveau());
    }
}
