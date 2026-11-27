package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.repository.EntreeAuditRepository;

import com.ipnet.vibes.entity.EntreeAudit;
import com.ipnet.vibes.service.interfaces.PisteAudit;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Clock;
import java.util.UUID;

@Component
public class PisteAuditBase implements PisteAudit {

    private final EntreeAuditRepository journal;
    private final Clock clock;

    public PisteAuditBase(EntreeAuditRepository journal, Clock clock) {
        this.journal = journal;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void noter(UUID acteurId, String action, String entite, String reference) {
        String ip = null;
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes servlet) {
            ip = servlet.getRequest().getRemoteAddr();
        }
        journal.save(new EntreeAudit(acteurId, action, entite, reference, ip, clock.instant()));
    }
}
