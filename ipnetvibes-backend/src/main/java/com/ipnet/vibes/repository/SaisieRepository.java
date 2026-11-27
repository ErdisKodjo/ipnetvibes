package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Saisie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SaisieRepository extends IdentifieRepository<Saisie> {

    Optional<Saisie> findByConversationIdAndUtilisateurId(UUID conversationId, UUID utilisateurId);

    List<Saisie> findByConversationIdAndJusquaAfter(UUID conversationId, Instant maintenant);
}
