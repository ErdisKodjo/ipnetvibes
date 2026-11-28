package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.Story;

import java.time.Instant;
import java.util.UUID;
import java.util.List;

public interface StoryRepository extends IdentifieRepository<Story> {

    List<Story> findByExpireLeAfterOrderByExpireLeAsc(Instant instant);

    List<Story> findByExpireLeBefore(Instant instant);

    /** A9 — stories d'un membre, pour l'anonymisation de son compte. */
    List<Story> findByAuteurId(UUID auteurId);

    long deleteByExpireLeBefore(Instant instant);
}
