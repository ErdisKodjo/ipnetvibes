package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.Publication;
import com.ipnet.vibes.entity.Visibilite;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface RecherchePublicationRepository {

    /**
     * A2 — recherche par concordance dans les publications du fil, en
     * respectant exactement la visibilité du fil (cercles du membre).
     */
    @Query("""
            select p from Publication p
            where p.clubId is null
              and lower(p.contenu) like lower(concat('%', :terme, '%'))
              and (p.auteurId = :moi
               or p.visibilite = :etablissement
               or (p.visibilite = :visibiliteFiliere and p.filiereId = :filiere)
               or (p.visibilite = :visibiliteGroupe and p.groupeId = :groupe))
            order by p.creeLe desc
            """)
    List<Publication> rechercher(@Param("terme") String terme,
                                 @Param("moi") UUID moi,
                                 @Param("filiere") UUID filiere,
                                 @Param("groupe") UUID groupe,
                                 @Param("etablissement") Visibilite etablissement,
                                 @Param("visibiliteFiliere") Visibilite visibiliteFiliere,
                                 @Param("visibiliteGroupe") Visibilite visibiliteGroupe,
                                 Pageable limite);

    /**
     * A4 — fil paginé par curseur (keyset) : le client transmet le couple
     * (date de création, identifiant) du dernier élément reçu ; on renvoie
     * ce qui précède strictement. Pas de relecture des pages précédentes,
     * et aucune publication sautée ou répétée quand le fil s'anime.
     */
    @Query("""
            select p from Publication p
            where p.clubId is null
              and (p.auteurId = :moi
               or p.visibilite = :etablissement
               or (p.visibilite = :visibiliteFiliere and p.filiereId = :filiere)
               or (p.visibilite = :visibiliteGroupe and p.groupeId = :groupe))
              and (p.creeLe < :curseurDate
               or (p.creeLe = :curseurDate and p.publicId < :curseurId))
            order by p.creeLe desc, p.publicId desc
            """)
    List<Publication> filApres(@Param("moi") UUID moi,
                               @Param("filiere") UUID filiere,
                               @Param("groupe") UUID groupe,
                               @Param("etablissement") Visibilite etablissement,
                               @Param("visibiliteFiliere") Visibilite visibiliteFiliere,
                               @Param("visibiliteGroupe") Visibilite visibiliteGroupe,
                               @Param("curseurDate") Instant curseurDate,
                               @Param("curseurId") UUID curseurId,
                               Pageable limite);

    /**
     * A4 — première page du fil par curseur (aucun curseur transmis).
     */
    @Query("""
            select p from Publication p
            where p.clubId is null
              and (p.auteurId = :moi
               or p.visibilite = :etablissement
               or (p.visibilite = :visibiliteFiliere and p.filiereId = :filiere)
               or (p.visibilite = :visibiliteGroupe and p.groupeId = :groupe))
            order by p.creeLe desc, p.publicId desc
            """)
    List<Publication> filPremierePage(@Param("moi") UUID moi,
                                      @Param("filiere") UUID filiere,
                                      @Param("groupe") UUID groupe,
                                      @Param("etablissement") Visibilite etablissement,
                                      @Param("visibiliteFiliere") Visibilite visibiliteFiliere,
                                      @Param("visibiliteGroupe") Visibilite visibiliteGroupe,
                                      Pageable limite);
}
