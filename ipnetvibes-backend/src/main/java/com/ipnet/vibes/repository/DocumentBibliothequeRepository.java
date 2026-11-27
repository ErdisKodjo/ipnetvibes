package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.DocumentBibliotheque;

import java.util.List;
import java.util.UUID;

public interface DocumentBibliothequeRepository extends IdentifieRepository<DocumentBibliotheque> {

    List<DocumentBibliotheque> findByFiliereIdOrderByTitreAsc(UUID filiereId);
}
