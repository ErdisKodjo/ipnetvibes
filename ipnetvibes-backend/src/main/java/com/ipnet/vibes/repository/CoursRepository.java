package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CoursRepository extends IdentifieRepository<Cours> {

    List<Cours> findByEnseignantId(UUID enseignantId);
}
