package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface QuizRepository extends IdentifieRepository<Quiz> {

    List<Quiz> findByCoursId(UUID coursId);
}
