package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.OptionSondage;

import java.util.List;
import java.util.UUID;

public interface OptionSondageRepository extends IdentifieRepository<OptionSondage> {

    List<OptionSondage> findBySondageIdOrderByOrdreAsc(UUID sondageId);
}
