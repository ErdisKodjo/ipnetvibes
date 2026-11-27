package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Signalement;
import com.ipnet.vibes.entity.StatutSignalement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SignalementRepository extends IdentifieRepository<Signalement> {

    List<Signalement> findByRapporteurIdOrderByCreeLeDesc(UUID rapporteurId);

    List<Signalement> findAllByOrderByCreeLeDesc();

    long countByStatut(StatutSignalement statut);
}
