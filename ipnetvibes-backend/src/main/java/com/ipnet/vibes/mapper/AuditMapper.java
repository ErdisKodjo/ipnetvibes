package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.EntreeAudit;
import com.ipnet.vibes.dto.response.AuditResponse;

public final class AuditMapper {

    private AuditMapper() {
    }

    public static AuditResponse from(EntreeAudit entree) {
        return new AuditResponse(entree.getActeurId(), entree.getAction(), entree.getEntite(), entree.getReference(), entree.getIp(), entree.getDateAction());
    }
}
