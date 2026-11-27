package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.TentativeQuiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TentativeQuizRepository extends IdentifieRepository<TentativeQuiz> {

    long countByQuizIdAndEtudiantId(UUID quizId, UUID etudiantId);
}
