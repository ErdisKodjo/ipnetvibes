package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Publication;
import com.ipnet.vibes.entity.Visibilite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PublicationRepository extends IdentifieRepository<Publication>, RecherchePublicationRepository {

    @Query("""
            select p from Publication p
            where p.clubId is null
              and (p.auteurId = :moi
               or p.visibilite = :etablissement
               or (p.visibilite = :visibiliteFiliere and p.filiereId = :filiere)
               or (p.visibilite = :visibiliteGroupe and p.groupeId = :groupe))
            """)
    Page<Publication> fil(@Param("moi") UUID moi,
                          @Param("filiere") UUID filiere,
                          @Param("groupe") UUID groupe,
                          @Param("etablissement") Visibilite etablissement,
                          @Param("visibiliteFiliere") Visibilite visibiliteFiliere,
                          @Param("visibiliteGroupe") Visibilite visibiliteGroupe,
                          Pageable pageable);

    List<Publication> findByClubIdOrderByCreeLeDesc(UUID clubId);

    List<Publication> findByAuteurIdOrderByCreeLeAsc(UUID auteurId);
}
