package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Commentaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface CommentaireRepository extends IdentifieRepository<Commentaire> {

    List<Commentaire> findByPublicationIdOrderByCreeLeAsc(UUID publicationId);

    /** A9 — commentaires d'un membre, pour l'anonymisation de son compte. */
    List<Commentaire> findByAuteurId(UUID auteurId);

    @Modifying
    @Query("delete from Commentaire c where c.publicationId = :publicationId and c.parentId is not null")
    void deleteReponses(UUID publicationId);

    @Modifying
    @Query("delete from Commentaire c where c.publicationId = :publicationId")
    void deleteByPublicationId(UUID publicationId);

    @Modifying
    @Query("delete from Commentaire c where c.parentId = :parentId")
    void deleteByParentId(UUID parentId);
}
