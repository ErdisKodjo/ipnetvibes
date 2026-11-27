package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.AppareilPush;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppareilPushRepository extends IdentifieRepository<AppareilPush> {

    Optional<AppareilPush> findByJeton(String jeton);

    List<AppareilPush> findByUtilisateurId(UUID utilisateurId);

    void deleteByJetonAndUtilisateurId(String jeton, UUID utilisateurId);
}
