package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.SeanceMapper;

import com.ipnet.vibes.dto.response.SeanceResponse;

import com.ipnet.vibes.dto.request.SeanceRequest;

import com.ipnet.vibes.service.interfaces.EmploiDuTempsService;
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
public class SeanceController {

    private final EmploiDuTempsService emploi;

    public SeanceController(EmploiDuTempsService emploi) {
        this.emploi = emploi;
    }

    @PostMapping("/seances")
    public SeanceResponse planifier(@Valid @RequestBody SeanceRequest request) {
        return SeanceMapper.from(emploi.planifier(
                request.filiereId(), request.coursId(), request.salle(), request.jour(), request.heureDebut(), request.heureFin()));
    }

    @GetMapping("/filieres/{id}/seances")
    public List<SeanceResponse> lister(@PathVariable UUID id) {
        return emploi.deLaFiliere(id).stream().map(SeanceMapper::from).toList();
    }

    @GetMapping(value = "/filieres/{id}/seances/ical", produces = "text/calendar")
    public String ical(@PathVariable UUID id) {
        return emploi.ical(id);
    }

}
