package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Groupe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GroupeRepository extends IdentifieRepository<Groupe> {

    Optional<Groupe> findFirstByNomIgnoreCaseAndFiliere_PublicId(String nom, UUID filiereId);
}
