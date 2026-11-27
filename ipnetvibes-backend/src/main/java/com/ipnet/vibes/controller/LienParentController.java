package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.LienParentRequest;
import com.ipnet.vibes.dto.response.EnfantResponse;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.service.interfaces.LienParentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class LienParentController {

    private final LienParentService liens;

    public LienParentController(LienParentService liens) {
        this.liens = liens;
    }

    @PostMapping("/liens-parent")
    public void lier(@Valid @RequestBody LienParentRequest request) {
        liens.lier(request.parentId(), request.etudiantId());
    }

    @GetMapping("/enfants")
    public List<EnfantResponse> enfants() {
        return liens.enfants().stream().map(this::reponse).toList();
    }

    private EnfantResponse reponse(Utilisateur etudiant) {
        UUID filiereId = etudiant.getFiliere() == null ? null : etudiant.getFiliere().getPublicId();
        return new EnfantResponse(etudiant.getPublicId(), etudiant.getNom(), etudiant.getPrenom(), filiereId);
    }
}
