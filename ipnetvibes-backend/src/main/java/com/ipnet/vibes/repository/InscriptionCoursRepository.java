package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.InscriptionCours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InscriptionCoursRepository extends IdentifieRepository<InscriptionCours> {

    boolean existsByCoursIdAndEtudiantId(UUID coursId, UUID etudiantId);

    List<InscriptionCours> findByEtudiantId(UUID etudiantId);

    List<InscriptionCours> findByCoursId(UUID coursId);
}
