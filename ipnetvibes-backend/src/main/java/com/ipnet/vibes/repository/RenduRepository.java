package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Rendu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RenduRepository extends IdentifieRepository<Rendu> {

    Optional<Rendu> findByDevoirIdAndEtudiantId(UUID devoirId, UUID etudiantId);
}
