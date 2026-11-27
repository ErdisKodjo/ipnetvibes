package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Reaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ReactionRepository extends IdentifieRepository<Reaction> {

    Optional<Reaction> findByPublicationIdAndAuteurId(UUID publicationId, UUID auteurId);

    long countByPublicationId(UUID publicationId);

    @Modifying
    @Query("delete from Reaction r where r.publicationId = :publicationId")
    void deleteByPublicationId(UUID publicationId);
}
