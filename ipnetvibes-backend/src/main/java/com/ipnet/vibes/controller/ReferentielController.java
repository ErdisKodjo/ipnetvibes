package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.FiliereMapper;
import com.ipnet.vibes.mapper.GroupeMapper;

import com.ipnet.vibes.dto.response.GroupeResponse;

import com.ipnet.vibes.dto.response.FiliereResponse;

import com.ipnet.vibes.dto.request.GroupeRequest;

import com.ipnet.vibes.dto.request.FiliereRequest;

import com.ipnet.vibes.service.interfaces.ReferentielService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ReferentielController {

    private final ReferentielService referentiel;

    public ReferentielController(ReferentielService referentiel) {
        this.referentiel = referentiel;
    }

    @GetMapping("/filieres")
    public List<FiliereResponse> filieres() {
        return referentiel.filieres().stream().map(FiliereMapper::from).toList();
    }

    @PostMapping("/filieres")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR','ADMINISTRATIF')")
    public FiliereResponse creerFiliere(@Valid @RequestBody FiliereRequest request) {
        return FiliereMapper.from(referentiel.creerFiliere(request.nom(), request.niveau()));
    }

    @PostMapping("/groupes")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR','ADMINISTRATIF')")
    public GroupeResponse creerGroupe(@Valid @RequestBody GroupeRequest request) {
        return GroupeMapper.from(referentiel.creerGroupe(request.nom(), request.filiereId()));
    }

}
