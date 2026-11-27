package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Annonce;
import com.ipnet.vibes.dto.response.AnnonceResponse;

public final class AnnonceMapper {

    private AnnonceMapper() {
    }

    public static AnnonceResponse from(Annonce annonce) {
        return new AnnonceResponse(annonce.getPublicId(), annonce.getTitre(), annonce.getMessage(), annonce.isPrioritaire(), annonce.getCreeLe());
    }
}
