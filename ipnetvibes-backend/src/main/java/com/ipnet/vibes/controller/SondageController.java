package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.SondageRequest;
import com.ipnet.vibes.dto.request.VoteRequest;
import com.ipnet.vibes.dto.response.SondageResponse;
import com.ipnet.vibes.service.interfaces.SondageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/publications/{id}/sondage")
public class SondageController {

    private final SondageService sondages;

    public SondageController(SondageService sondages) {
        this.sondages = sondages;
    }

    @PostMapping
    public SondageResponse creer(@PathVariable UUID id, @Valid @RequestBody SondageRequest request) {
        return reponse(sondages.creer(id, request.question(), request.cloture(), request.options()));
    }

    @GetMapping
    public SondageResponse consulter(@PathVariable UUID id) {
        return reponse(sondages.consulter(id));
    }

    @PostMapping("/votes")
    public SondageResponse voter(@PathVariable UUID id, @Valid @RequestBody VoteRequest request) {
        return reponse(sondages.voter(id, request.optionId()));
    }

    private SondageResponse reponse(SondageService.Vue vue) {
        return new SondageResponse(vue.publicId(), vue.question(), vue.cloture(), vue.ouvert(), vue.choix(),
                vue.options().stream().map(option -> new SondageResponse.Option(option.publicId(), option.libelle(), option.voix())).toList());
    }
}
