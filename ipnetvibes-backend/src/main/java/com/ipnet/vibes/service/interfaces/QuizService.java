package com.ipnet.vibes.service.interfaces;

import tools.jackson.databind.JsonNode;
import com.ipnet.vibes.entity.Quiz;
import com.ipnet.vibes.entity.TypeQuestion;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface QuizService {

public record QuizResume(UUID publicId, String titre, int tentativesMax, int dureeMin) {
}

public record QuizVue(UUID publicId, String titre, int tentativesMax, int dureeMin, List<QuestionVue> questions) {
}

public record QuestionVue(int position, TypeQuestion type, String enonce, BigDecimal bareme, JsonNode propositions) {
}

public record Resultat(BigDecimal score, String statut) {
}

    Quiz creer(UUID coursId, String titre, int tentativesMax, int dureeMin, JsonNode questionsSaisies);
    List<QuizResume> duCours(UUID coursId);
    QuizVue consulter(UUID quizId);
    Resultat soumettre(UUID quizId, JsonNode reponses);
}
