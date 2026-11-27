package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.AppelRequest;
import com.ipnet.vibes.dto.response.LigneAppelResponse;
import com.ipnet.vibes.service.interfaces.AppelService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/seances/{id}/appel")
public class AppelController {

    private final AppelService appel;

    public AppelController(AppelService appel) {
        this.appel = appel;
    }

    @GetMapping
    public List<LigneAppelResponse> consulter(@PathVariable UUID id,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate jour) {
        return appel.consulter(id, jour).stream().map(this::reponse).toList();
    }

    @PutMapping
    public List<LigneAppelResponse> enregistrer(@PathVariable UUID id, @Valid @RequestBody AppelRequest request) {
        List<AppelService.Saisie> saisies = request.lignes().stream()
                .map(ligne -> new AppelService.Saisie(ligne.etudiantId(), ligne.present()))
                .toList();
        return appel.enregistrer(id, request.jour(), saisies).stream().map(this::reponse).toList();
    }

    private LigneAppelResponse reponse(AppelService.Ligne ligne) {
        return new LigneAppelResponse(ligne.publicId(), ligne.etudiantId(), ligne.nom(), ligne.prenom(),
                ligne.present(), ligne.saisi(), ligne.jour());
    }
}
