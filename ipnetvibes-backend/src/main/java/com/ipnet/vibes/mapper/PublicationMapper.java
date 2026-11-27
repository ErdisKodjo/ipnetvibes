package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Publication;
import com.ipnet.vibes.dto.response.PublicationResponse;

public final class PublicationMapper {

    private PublicationMapper() {
    }

    public static PublicationResponse from(Publication publication) {
        return new PublicationResponse(publication.getPublicId(), publication.getAuteurId(), publication.getContenu(),
                publication.getVisibilite(), publication.getCreeLe());
    }
}
