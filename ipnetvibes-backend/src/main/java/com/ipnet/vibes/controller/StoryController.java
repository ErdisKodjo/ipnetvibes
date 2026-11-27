package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.StoryRequest;
import com.ipnet.vibes.dto.response.StoryResponse;
import com.ipnet.vibes.service.interfaces.StoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stories")
public class StoryController {

    private final StoryService stories;

    public StoryController(StoryService stories) {
        this.stories = stories;
    }

    @GetMapping
    public List<StoryResponse> lister() {
        return stories.visibles().stream().map(this::reponse).toList();
    }

    @PostMapping
    public StoryResponse publier(@Valid @RequestBody StoryRequest request) {
        return reponse(stories.publier(request.texte(), request.expireLe()));
    }

    private StoryResponse reponse(StoryService.Vue vue) {
        return new StoryResponse(vue.publicId(), vue.auteurId(), vue.nom(), vue.prenom(), vue.texte(), vue.expireLe());
    }
}
