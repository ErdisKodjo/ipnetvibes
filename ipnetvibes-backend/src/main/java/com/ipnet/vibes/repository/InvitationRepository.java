package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Invitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface InvitationRepository extends IdentifieRepository<Invitation> {

    Optional<Invitation> findByTokenHash(String tokenHash);

    long deleteByExpireLeBefore(Instant instant);

    long deleteByUtiliseeLeBefore(Instant instant);
}
