package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.MembreGroupeTravail;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembreGroupeTravailRepository extends IdentifieRepository<MembreGroupeTravail> {

    List<MembreGroupeTravail> findByGroupeId(UUID groupeId);

    Optional<MembreGroupeTravail> findByGroupeIdAndUtilisateurId(UUID groupeId, UUID utilisateurId);

    boolean existsByGroupeIdAndUtilisateurId(UUID groupeId, UUID utilisateurId);
}
