package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Seance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SeanceRepository extends IdentifieRepository<Seance> {

    List<Seance> findByFiliereIdOrderByJourAscHeureDebutAsc(UUID filiereId);
}
