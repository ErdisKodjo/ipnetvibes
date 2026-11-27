package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.EntreeAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EntreeAuditRepository extends IdentifieRepository<EntreeAudit> {

    Page<EntreeAudit> findAllByOrderByDateActionDesc(Pageable pageable);
}
