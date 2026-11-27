package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.LigneDigest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LigneDigestRepository extends IdentifieRepository<LigneDigest> {

    List<LigneDigest> findByDestinataireId(UUID destinataireId);
}
