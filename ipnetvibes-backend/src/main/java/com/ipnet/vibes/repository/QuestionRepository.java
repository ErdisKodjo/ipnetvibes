package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface QuestionRepository extends IdentifieRepository<Question> {

    List<Question> findByQuizIdOrderByPositionAsc(UUID quizId);
}
