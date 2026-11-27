package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ParticipantRepository extends IdentifieRepository<Participant> {

    List<Participant> findByConversationId(UUID conversationId);

    Optional<Participant> findByConversationIdAndUtilisateurId(UUID conversationId, UUID utilisateurId);

    boolean existsByConversationIdAndUtilisateurId(UUID conversationId, UUID utilisateurId);
}
