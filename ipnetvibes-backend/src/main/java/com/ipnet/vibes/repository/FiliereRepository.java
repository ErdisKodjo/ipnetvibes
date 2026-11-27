package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FiliereRepository extends IdentifieRepository<Filiere> {

    Optional<Filiere> findFirstByNomIgnoreCase(String nom);
}
