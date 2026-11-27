package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Ressource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RessourceRepository extends IdentifieRepository<Ressource> {

    List<Ressource> findByChapitreId(UUID chapitreId);
}
