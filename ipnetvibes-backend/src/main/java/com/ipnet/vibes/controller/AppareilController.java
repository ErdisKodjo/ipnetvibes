package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.AppareilPushRequest;
import com.ipnet.vibes.dto.response.AppareilPushResponse;
import com.ipnet.vibes.entity.AppareilPush;
import com.ipnet.vibes.service.interfaces.AppareilPushService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/appareils")
public class AppareilController {

    private final AppareilPushService appareils;

    public AppareilController(AppareilPushService appareils) {
        this.appareils = appareils;
    }

    @PostMapping
    public AppareilPushResponse enregistrer(@Valid @RequestBody AppareilPushRequest request) {
        AppareilPush appareil = appareils.enregistrer(request.jeton(), request.plateforme());
        return new AppareilPushResponse(appareil.getPublicId(), appareil.getPlateforme(), appareil.getDerniereVue());
    }

    @DeleteMapping
    public void retirer(@Valid @RequestBody AppareilPushRequest request) {
        appareils.retirer(request.jeton());
    }
}
