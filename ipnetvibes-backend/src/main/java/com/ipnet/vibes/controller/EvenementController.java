package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.EvenementMapper;

import com.ipnet.vibes.dto.response.EvenementResponse;

import com.ipnet.vibes.dto.request.EvenementRequest;

import com.ipnet.vibes.service.interfaces.EvenementService;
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
@RequestMapping("/api/v1/evenements")
public class EvenementController {

    private final EvenementService evenements;

    public EvenementController(EvenementService evenements) {
        this.evenements = evenements;
    }

    @GetMapping
    public List<EvenementResponse> lister() {
        return evenements.visibles().stream().map(EvenementMapper::from).toList();
    }

    @PostMapping
    public EvenementResponse creer(@Valid @RequestBody EvenementRequest request) {
        return EvenementMapper.from(evenements.creer(
                request.titre(), request.description(), request.lieu(), request.debut(), request.fin(), request.capacite()));
    }

    @GetMapping("/{id}")
    public EvenementResponse lire(@PathVariable UUID id) {
        return EvenementMapper.from(evenements.lire(id));
    }

    @PostMapping("/{id}/publication")
    public EvenementResponse publier(@PathVariable UUID id) {
        return EvenementMapper.from(evenements.publier(id));
    }

    @PostMapping("/{id}/cloture")
    public EvenementResponse cloturer(@PathVariable UUID id) {
        return EvenementMapper.from(evenements.terminer(id));
    }

    @PostMapping("/{id}/inscriptions")
    public void inscrire(@PathVariable UUID id) {
        evenements.inscrire(id);
    }

    /**
     * A14 — calendrier iCal des événements publiés à venir, pour l'ajouter
     * à son agenda en un clic.
     */
    @GetMapping(value = "/ical", produces = "text/calendar")
    public String ical() {
        return evenements.ical();
    }

}
