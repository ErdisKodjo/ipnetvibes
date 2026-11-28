package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.JetonReinitialisation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.time.Instant;
import java.util.UUID;

public interface JetonReinitialisationRepository extends IdentifieRepository<JetonReinitialisation> {

    Optional<JetonReinitialisation> findByTokenHash(String tokenHash);

    long deleteByExpireLeBefore(Instant instant);
}
