package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.LienParent;

import java.util.List;
import java.util.UUID;

public interface LienParentRepository extends IdentifieRepository<LienParent> {

    List<LienParent> findByParentId(UUID parentId);

    boolean existsByParentIdAndEtudiantId(UUID parentId, UUID etudiantId);
}
