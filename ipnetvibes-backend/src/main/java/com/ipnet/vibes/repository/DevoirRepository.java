package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Devoir;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface DevoirRepository extends IdentifieRepository<Devoir> {

    List<Devoir> findByCoursId(UUID coursId);

    List<Devoir> findByDateLimiteGreaterThanEqualAndDateLimiteLessThan(Instant debut, Instant fin);
}
