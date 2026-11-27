package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.Badge;

import java.util.List;

public interface BadgeRepository extends IdentifieRepository<Badge> {

    boolean existsByNomIgnoreCase(String nom);

    List<Badge> findAllByOrderByNomAsc();
}
