package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.BadgeObtenu;

import java.util.List;
import java.util.UUID;

public interface BadgeObtenuRepository extends IdentifieRepository<BadgeObtenu> {

    List<BadgeObtenu> findByUtilisateurId(UUID utilisateurId);

    boolean existsByBadgeIdAndUtilisateurId(UUID badgeId, UUID utilisateurId);
}
