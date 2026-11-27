package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.MediaPublication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface MediaPublicationRepository extends IdentifieRepository<MediaPublication> {

    List<MediaPublication> findByPublicationId(UUID publicationId);

    @Modifying
    @Query("delete from MediaPublication m where m.publicationId = :publicationId")
    void deleteByPublicationId(UUID publicationId);
}
