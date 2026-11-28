package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.UUID;

public interface NotificationRepository extends IdentifieRepository<Notification> {

    Page<Notification> findByDestinataireId(UUID destinataireId, Pageable pageable);

    long countByDestinataireIdAndType(UUID destinataireId, String type);

    long deleteByCreeLeBefore(Instant instant);
}
