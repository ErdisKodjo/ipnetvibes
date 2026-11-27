package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.RappelEnvoye;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RappelEnvoyeRepository extends IdentifieRepository<RappelEnvoye> {

    boolean existsByCle(String cle);
}
