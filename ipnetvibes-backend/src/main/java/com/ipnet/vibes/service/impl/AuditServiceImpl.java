package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.AuditService;

import com.ipnet.vibes.entity.EntreeAudit;
import com.ipnet.vibes.repository.EntreeAuditRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditServiceImpl implements AuditService {

    private final EntreeAuditRepository journal;

    public AuditServiceImpl(EntreeAuditRepository journal) {
        this.journal = journal;
    }

    @Transactional(readOnly = true)
    public Page<EntreeAudit> page(int page, int taille) {
        return journal.findAllByOrderByDateActionDesc(PageRequest.of(page, taille));
    }
}
