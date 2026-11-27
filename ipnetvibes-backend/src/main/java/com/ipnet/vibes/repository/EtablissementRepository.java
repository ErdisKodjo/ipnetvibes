package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.Etablissement;

import java.util.Optional;

public interface EtablissementRepository extends IdentifieRepository<Etablissement> {

    Optional<Etablissement> findFirstByOrderByIdAsc();
}
