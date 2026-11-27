package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.response.QuizCree;

import com.ipnet.vibes.dto.request.TentativeRequest;

import com.ipnet.vibes.dto.request.QuizRequest;

import com.ipnet.vibes.service.interfaces.QuizService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class QuizController {

    private final QuizService quiz;

    public QuizController(QuizService quiz) {
        this.quiz = quiz;
    }

    @PostMapping("/cours/{coursId}/quiz")
    public QuizCree creer(@PathVariable UUID coursId, @Valid @RequestBody QuizRequest request) {
        var cree = quiz.creer(coursId, request.titre(), request.tentativesMax(), request.dureeMin(), request.questions());
        return new QuizCree(cree.getPublicId(), cree.getTitre());
    }

    @GetMapping("/cours/{coursId}/quiz")
    public List<QuizService.QuizResume> lister(@PathVariable UUID coursId) {
        return quiz.duCours(coursId);
    }

    @GetMapping("/quiz/{id}")
    public QuizService.QuizVue consulter(@PathVariable UUID id) {
        return quiz.consulter(id);
    }

    @PostMapping("/quiz/{id}/tentatives")
    public QuizService.Resultat soumettre(@PathVariable UUID id, @Valid @RequestBody TentativeRequest request) {
        return quiz.soumettre(id, request.reponses());
    }

}
