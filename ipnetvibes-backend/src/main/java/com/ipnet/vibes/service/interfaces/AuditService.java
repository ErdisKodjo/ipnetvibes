package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.EntreeAudit;
import org.springframework.data.domain.Page;

public interface AuditService {

    Page<EntreeAudit> page(int page, int taille);
}
