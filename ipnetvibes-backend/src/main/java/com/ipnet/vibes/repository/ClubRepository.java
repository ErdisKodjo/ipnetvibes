package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.Club;

import java.util.List;

public interface ClubRepository extends IdentifieRepository<Club> {

    boolean existsByNomIgnoreCase(String nom);

    List<Club> findAllByOrderByNomAsc();
}
