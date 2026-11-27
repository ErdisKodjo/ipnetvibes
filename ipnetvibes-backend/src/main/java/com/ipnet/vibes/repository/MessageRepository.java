package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface MessageRepository extends IdentifieRepository<Message> {

    Page<Message> findByConversationIdAndEnvoyeLeAfter(UUID conversationId, Instant depuis, Pageable pageable);

    List<Message> findByAuteurIdOrderByEnvoyeLeAsc(UUID auteurId);
}
