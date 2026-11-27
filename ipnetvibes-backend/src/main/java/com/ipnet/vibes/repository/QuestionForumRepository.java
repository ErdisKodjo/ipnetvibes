package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.QuestionForum;

import java.util.List;
import java.util.UUID;

public interface QuestionForumRepository extends IdentifieRepository<QuestionForum> {

    List<QuestionForum> findByCoursIdOrderByCreeLeDesc(UUID coursId);
}
