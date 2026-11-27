package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.Absence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AbsenceRepository extends IdentifieRepository<Absence> {

    List<Absence> findBySeanceIdAndJour(UUID seanceId, LocalDate jour);

    Optional<Absence> findBySeanceIdAndEtudiantIdAndJour(UUID seanceId, UUID etudiantId, LocalDate jour);
}
