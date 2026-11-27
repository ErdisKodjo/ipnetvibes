package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Cours;
import com.ipnet.vibes.dto.response.CoursResponse;

public final class CoursMapper {

    private CoursMapper() {
    }

    public static CoursResponse from(Cours cours) {
        return new CoursResponse(cours.getPublicId(), cours.getNom(), cours.getCode(), cours.getFiliereId(), cours.getAnnee());
    }
}
