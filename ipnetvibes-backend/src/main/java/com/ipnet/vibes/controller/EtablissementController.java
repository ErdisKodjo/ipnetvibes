package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.EtablissementRequest;
import com.ipnet.vibes.dto.response.EtablissementResponse;
import com.ipnet.vibes.entity.Etablissement;
import com.ipnet.vibes.service.interfaces.EtablissementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/etablissement")
public class EtablissementController {

    private final EtablissementService etablissement;

    public EtablissementController(EtablissementService etablissement) {
        this.etablissement = etablissement;
    }

    @GetMapping
    public EtablissementResponse lire() {
        return reponse(etablissement.courant());
    }

    @PutMapping
    public EtablissementResponse enregistrer(@Valid @RequestBody EtablissementRequest request) {
        return reponse(etablissement.enregistrer(request.nom(), request.fuseau(), request.annee()));
    }

    private EtablissementResponse reponse(Etablissement etablissement) {
        return new EtablissementResponse(
                etablissement.getPublicId(), etablissement.getNom(), etablissement.getFuseau(), etablissement.getAnnee());
    }
}
