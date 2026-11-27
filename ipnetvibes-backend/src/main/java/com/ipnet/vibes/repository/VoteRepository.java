package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.Vote;

import java.util.Optional;
import java.util.UUID;

public interface VoteRepository extends IdentifieRepository<Vote> {

    Optional<Vote> findBySondageIdAndAuteurId(UUID sondageId, UUID auteurId);

    long countByOptionId(UUID optionId);
}
