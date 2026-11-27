package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Chapitre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChapitreRepository extends IdentifieRepository<Chapitre> {

    List<Chapitre> findByCoursIdOrderByOrdreAsc(UUID coursId);
}
