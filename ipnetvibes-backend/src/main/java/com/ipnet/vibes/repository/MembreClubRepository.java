package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.MembreClub;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembreClubRepository extends IdentifieRepository<MembreClub> {

    boolean existsByClubIdAndUtilisateurId(UUID clubId, UUID utilisateurId);

    Optional<MembreClub> findByClubIdAndUtilisateurId(UUID clubId, UUID utilisateurId);

    long countByClubId(UUID clubId);

    List<MembreClub> findByUtilisateurId(UUID utilisateurId);
}
