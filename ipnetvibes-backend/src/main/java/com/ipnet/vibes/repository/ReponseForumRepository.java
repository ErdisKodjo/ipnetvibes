package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.ReponseForum;

import java.util.List;
import java.util.UUID;

public interface ReponseForumRepository extends IdentifieRepository<ReponseForum> {

    List<ReponseForum> findByQuestionIdOrderByCreeLeAsc(UUID questionId);

    long countByQuestionId(UUID questionId);
}
