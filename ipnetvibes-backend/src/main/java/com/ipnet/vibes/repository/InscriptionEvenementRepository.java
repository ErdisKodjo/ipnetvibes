package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.InscriptionEvenement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InscriptionEvenementRepository extends IdentifieRepository<InscriptionEvenement> {

    boolean existsByEvenementIdAndParticipantId(UUID evenementId, UUID participantId);

    long countByEvenementId(UUID evenementId);

    List<InscriptionEvenement> findByEvenementId(UUID evenementId);
}
