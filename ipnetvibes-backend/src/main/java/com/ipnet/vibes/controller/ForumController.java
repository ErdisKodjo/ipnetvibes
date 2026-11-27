package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.QuestionForumRequest;
import com.ipnet.vibes.dto.request.ReponseForumRequest;
import com.ipnet.vibes.dto.response.QuestionForumResponse;
import com.ipnet.vibes.dto.response.ReponseForumResponse;
import com.ipnet.vibes.service.interfaces.ForumService;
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
public class ForumController {

    private final ForumService forum;

    public ForumController(ForumService forum) {
        this.forum = forum;
    }

    @GetMapping("/cours/{coursId}/forum")
    public List<QuestionForumResponse> lister(@PathVariable UUID coursId) {
        return forum.duCours(coursId).stream().map(this::question).toList();
    }

    @PostMapping("/cours/{coursId}/forum")
    public QuestionForumResponse poser(@PathVariable UUID coursId, @Valid @RequestBody QuestionForumRequest request) {
        return question(forum.poser(coursId, request.titre(), request.texte()));
    }

    @GetMapping("/forum/{id}/reponses")
    public List<ReponseForumResponse> reponses(@PathVariable UUID id) {
        return forum.reponses(id).stream().map(this::reponse).toList();
    }

    @PostMapping("/forum/{id}/reponses")
    public ReponseForumResponse repondre(@PathVariable UUID id, @Valid @RequestBody ReponseForumRequest request) {
        return reponse(forum.repondre(id, request.texte()));
    }

    private QuestionForumResponse question(ForumService.QuestionVue vue) {
        return new QuestionForumResponse(vue.publicId(), vue.auteurId(), vue.nom(), vue.prenom(), vue.titre(),
                vue.texte(), vue.creeLe(), vue.reponses());
    }

    private ReponseForumResponse reponse(ForumService.ReponseVue vue) {
        return new ReponseForumResponse(vue.publicId(), vue.auteurId(), vue.nom(), vue.prenom(), vue.texte(), vue.creeLe());
    }
}
