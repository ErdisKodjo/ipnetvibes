package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Evenement;
import com.ipnet.vibes.entity.StatutEvenement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface EvenementRepository extends IdentifieRepository<Evenement> {

    List<Evenement> findByStatutOrderByDebutAsc(StatutEvenement statut);

    List<Evenement> findByOrganisateurIdAndStatutOrderByDebutAsc(UUID organisateurId, StatutEvenement statut);

    List<Evenement> findByStatutAndDebutGreaterThanEqualAndDebutLessThanAndRappelEnvoyeFalse(
            StatutEvenement statut, Instant debut, Instant fin);

    List<Evenement> findByStatutAndFinLessThan(StatutEvenement statut, Instant fin);

    long countByStatut(StatutEvenement statut);
}
