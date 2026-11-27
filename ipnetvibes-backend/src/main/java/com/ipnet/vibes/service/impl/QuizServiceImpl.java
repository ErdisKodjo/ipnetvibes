package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.QuizService;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.ObjectMapper;
import com.ipnet.vibes.service.interfaces.StrategieQuestion;
import com.ipnet.vibes.entity.Question;
import com.ipnet.vibes.entity.Quiz;
import com.ipnet.vibes.entity.TentativeQuiz;
import com.ipnet.vibes.entity.TypeQuestion;
import com.ipnet.vibes.repository.QuestionRepository;
import com.ipnet.vibes.repository.QuizRepository;
import com.ipnet.vibes.repository.TentativeQuizRepository;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizs;
    private final QuestionRepository questions;
    private final TentativeQuizRepository tentatives;
    private final AccesCours acces;
    private final ObjectMapper json;
    private final Clock clock;
    private final Map<TypeQuestion, StrategieQuestion> strategies = new EnumMap<>(TypeQuestion.class);

    public QuizServiceImpl(QuizRepository quizs, QuestionRepository questions, TentativeQuizRepository tentatives,
                       AccesCours acces, ObjectMapper json, Clock clock, List<StrategieQuestion> strategies) {
        this.quizs = quizs;
        this.questions = questions;
        this.tentatives = tentatives;
        this.acces = acces;
        this.json = json;
        this.clock = clock;
        strategies.forEach(strategie -> this.strategies.put(strategie.type(), strategie));
    }

    @Transactional
    public Quiz creer(UUID coursId, String titre, int tentativesMax, int dureeMin, JsonNode questionsSaisies) {
        acces.exigerGestion(coursId);
        if (questionsSaisies == null || !questionsSaisies.isArray() || questionsSaisies.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "QUIZ_VIDE", "Un quiz contient au moins une question");
        }
        Quiz quiz = quizs.save(new Quiz(coursId, titre.trim(), tentativesMax, dureeMin));
        int position = 1;
        for (JsonNode saisie : questionsSaisies) {
            TypeQuestion type = TypeQuestion.valueOf(saisie.path("type").asText());
            questions.save(new Question(
                                        quiz.getPublicId(),
                    type,
                    saisie.path("enonce").asText(),
                    saisie.path("bareme").decimalValue(),
                    saisie.toString(),
                    position++
            ));
        }
        return quiz;
    }

    @Transactional(readOnly = true)
    public List<QuizService.QuizResume> duCours(UUID coursId) {
        acces.exigerLecture(coursId);
        return quizs.findByCoursId(coursId).stream()
                .map(quiz -> new QuizService.QuizResume(
                        quiz.getPublicId(), quiz.getTitre(), quiz.getTentativesMax(), quiz.getDureeMin()))
                .toList();
    }

    @Transactional(readOnly = true)
    public QuizService.QuizVue consulter(UUID quizId) {
        Quiz quiz = trouver(quizId);
        acces.exigerLecture(quiz.getCoursId());
        List<QuizService.QuestionVue> vues = questions.findByQuizIdOrderByPositionAsc(quizId).stream()
                .map(question -> new QuizService.QuestionVue(
                        question.getPosition(), question.getType(), question.getEnonce(), question.getBareme(), propositions(question)))
                .toList();
        return new QuizService.QuizVue(quiz.getPublicId(), quiz.getTitre(), quiz.getTentativesMax(), quiz.getDureeMin(), vues);
    }

    @Transactional
    public QuizService.Resultat soumettre(UUID quizId, JsonNode reponses) {
        Quiz quiz = trouver(quizId);
        acces.exigerLecture(quiz.getCoursId());
        var etudiant = acces.courant();
        if (etudiant.getRole() != RoleUtilisateur.ETUDIANT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul un étudiant passe un quiz");
        }
        if (tentatives.countByQuizIdAndEtudiantId(quizId, etudiant.getPublicId()) >= quiz.getTentativesMax()) {
            throw new ApiException(HttpStatus.CONFLICT, "TENTATIVES_EPUISEES", "Nombre de tentatives atteint");
        }
        if (reponses == null || !reponses.isArray()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "REPONSES_INVALIDES", "Les réponses doivent être une liste");
        }
        List<Question> liste = questions.findByQuizIdOrderByPositionAsc(quizId);
        if (reponses.size() != liste.size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "REPONSES_INVALIDES", "Une réponse est attendue par question");
        }
        BigDecimal score = BigDecimal.ZERO;
        for (int i = 0; i < liste.size(); i++) {
            Question question = liste.get(i);
            StrategieQuestion strategie = strategies.get(question.getType());
            try {
                score = score.add(strategie.noter(json.readTree(question.getContenuJson()), reponses.get(i), question.getBareme()));
            } catch (Exception exception) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "REPONSES_INVALIDES", "Réponse illisible");
            }
        }
        TentativeQuiz tentative = tentatives.save(new TentativeQuiz(
                quizId, etudiant.getPublicId(), reponses.toString(), score, clock.instant()));
        return new QuizService.Resultat(tentative.getScore(), tentative.getStatut());
    }

    private Quiz trouver(UUID quizId) {
        return quizs.findByPublicId(quizId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "QUIZ_INTROUVABLE", "Quiz introuvable"));
    }

    private JsonNode propositions(Question question) {
        JsonNode contenu = json.readTree(question.getContenuJson());
        ObjectNode visible = json.createObjectNode();
        if (question.getType() == TypeQuestion.QCM && contenu.path("choix").isArray()) {
            visible.set("choix", contenu.path("choix"));
        }
        if (question.getType() == TypeQuestion.ASSOCIATION && contenu.path("paires").isArray()) {
            ArrayNode gauches = json.createArrayNode();
            List<String> droites = new ArrayList<>();
            contenu.path("paires").forEach(paire -> {
                gauches.add(paire.path("gauche").asText());
                droites.add(paire.path("droite").asText());
            });
            Collections.sort(droites);
            visible.set("gauches", gauches);
            visible.set("droites", json.valueToTree(droites));
        }
        return visible;
    }

}
