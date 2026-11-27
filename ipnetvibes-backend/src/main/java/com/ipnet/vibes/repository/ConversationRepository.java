package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Conversation;
import com.ipnet.vibes.entity.TypeConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends IdentifieRepository<Conversation> {

    @Query("""
            select c from Conversation c
            where exists (
                select p from Participant p
                where p.conversationId = c.publicId and p.utilisateurId = :utilisateur
            )
            """)
    Page<Conversation> des(@Param("utilisateur") UUID utilisateur, Pageable pageable);

    @Query("""
            select c from Conversation c
            where c.type = :type
              and (select count(p) from Participant p where p.conversationId = c.publicId) = 2
              and exists (select p1 from Participant p1 where p1.conversationId = c.publicId and p1.utilisateurId = :a)
              and exists (select p2 from Participant p2 where p2.conversationId = c.publicId and p2.utilisateurId = :b)
            """)
    Optional<Conversation> privee(@Param("a") UUID a, @Param("b") UUID b, @Param("type") TypeConversation type);
}
