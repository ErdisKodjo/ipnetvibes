package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.QuestionForum;

import java.util.List;
import java.util.UUID;

public interface QuestionForumRepository extends IdentifieRepository<QuestionForum> {

    List<QuestionForum> findByCoursIdOrderByCreeLeDesc(UUID coursId);

    /**
     * A2 — questions de forum concordant avec le terme, dans les cours
     * que le membre suit ou enseigne.
     */
    @org.springframework.data.jpa.repository.Query("""
            select q from QuestionForum q
            where lower(q.titre) like lower(concat('%', :terme, '%'))
               or lower(q.texte) like lower(concat('%', :terme, '%'))
            order by q.creeLe desc
            """)
    java.util.List<QuestionForum> rechercher(@org.springframework.data.repository.query.Param("terme") String terme);
}
