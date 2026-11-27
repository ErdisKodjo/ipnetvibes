package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Groupe;
import com.ipnet.vibes.dto.response.GroupeResponse;

public final class GroupeMapper {

    private GroupeMapper() {
    }

    public static GroupeResponse from(Groupe groupe) {
        return new GroupeResponse(groupe.getPublicId(), groupe.getNom(), groupe.getFiliere().getPublicId());
    }
}
