package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.JetonRefresh;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface JetonRefreshRepository extends IdentifieRepository<JetonRefresh> {

    Optional<JetonRefresh> findByTokenHash(String tokenHash);

    @Modifying
    @Query("update JetonRefresh j set j.revoque = true where j.utilisateurId = :utilisateurId")
    void revoquerTous(UUID utilisateurId);
}
