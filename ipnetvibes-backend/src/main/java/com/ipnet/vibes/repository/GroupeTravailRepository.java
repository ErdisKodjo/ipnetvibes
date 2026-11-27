package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.GroupeTravail;

import java.util.List;
import java.util.UUID;

public interface GroupeTravailRepository extends IdentifieRepository<GroupeTravail> {

    List<GroupeTravail> findByCoursIdOrderByNomAsc(UUID coursId);

    boolean existsByCoursIdAndNomIgnoreCase(UUID coursId, String nom);
}
