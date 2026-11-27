package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Sanction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SanctionRepository extends IdentifieRepository<Sanction> {
}
