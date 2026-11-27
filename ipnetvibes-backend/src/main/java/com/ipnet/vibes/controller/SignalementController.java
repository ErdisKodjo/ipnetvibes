package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.SignalementMapper;

import com.ipnet.vibes.dto.response.SignalementResponse;

import com.ipnet.vibes.dto.response.SanctionResponse;

import com.ipnet.vibes.dto.request.SignalementRequest;

import com.ipnet.vibes.dto.request.SanctionRequest;

import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.service.interfaces.SignalementService;
import com.ipnet.vibes.entity.Sanction;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/signalements")
public class SignalementController {

    private final SignalementService signalements;

    public SignalementController(SignalementService signalements) {
        this.signalements = signalements;
    }

    @PostMapping
    public SignalementResponse deposer(@Valid @RequestBody SignalementRequest request) {
        return SignalementMapper.sansRapporteur(signalements.deposer(request.cibleType(), request.cibleId(), request.motif()));
    }

    @GetMapping
    public List<SignalementResponse> file() {
        boolean moderateur = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + RoleUtilisateur.ADMINISTRATEUR.name()));
        return signalements.file().stream()
                .map(signalement -> moderateur ? SignalementMapper.complet(signalement) : SignalementMapper.sansRapporteur(signalement))
                .toList();
    }

    @PostMapping("/{id}/prise-en-charge")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public SignalementResponse prendre(@PathVariable UUID id) {
        return SignalementMapper.complet(signalements.prendre(id));
    }

    @PostMapping("/{id}/sanctions")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public SanctionResponse sanctionner(@PathVariable UUID id, @Valid @RequestBody SanctionRequest request) {
        Sanction sanction = signalements.sanctionner(id, request.type(), request.dureeHeures());
        return new SanctionResponse(sanction.getPublicId(), sanction.getType(), sanction.getDebut(), sanction.getFin());
    }

}
