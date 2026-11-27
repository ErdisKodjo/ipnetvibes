package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.BadgeRequest;
import com.ipnet.vibes.dto.request.MembreGroupeRequest;
import com.ipnet.vibes.dto.response.BadgeResponse;
import com.ipnet.vibes.service.interfaces.BadgeService;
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
@RequestMapping("/api/v1/badges")
public class BadgeController {

    private final BadgeService badges;

    public BadgeController(BadgeService badges) {
        this.badges = badges;
    }

    @GetMapping
    public List<BadgeResponse> catalogue() {
        return badges.catalogue().stream().map(this::reponse).toList();
    }

    @GetMapping("/moi")
    public List<BadgeResponse> miens() {
        return badges.miens().stream().map(this::reponse).toList();
    }

    @PostMapping
    public BadgeResponse creer(@Valid @RequestBody BadgeRequest request) {
        return reponse(badges.creer(request.nom(), request.description()));
    }

    @PostMapping("/{id}/attributions")
    public BadgeResponse attribuer(@PathVariable UUID id, @Valid @RequestBody MembreGroupeRequest request) {
        return reponse(badges.attribuer(id, request.etudiantId()));
    }

    private BadgeResponse reponse(BadgeService.Vue vue) {
        return new BadgeResponse(vue.publicId(), vue.nom(), vue.description());
    }
}
