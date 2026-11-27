package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.Sondage;

import java.util.Optional;
import java.util.UUID;

public interface SondageRepository extends IdentifieRepository<Sondage> {

    Optional<Sondage> findByPublicationId(UUID publicationId);

    boolean existsByPublicationId(UUID publicationId);
}
