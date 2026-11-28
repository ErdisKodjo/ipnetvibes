package com.ipnet.vibes.controller;

import com.ipnet.vibes.service.interfaces.RechercheService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * A2 — recherche globale du campus : un seul champ, quatre natures de
 * résultats, filtrées par les cercles du membre.
 */
@RestController
@RequestMapping("/api/v1/recherche")
public class RechercheController {

    private final RechercheService recherche;

    public RechercheController(RechercheService recherche) {
        this.recherche = recherche;
    }

    @GetMapping
    public RechercheService.ResultatRecherche chercher(@RequestParam String q,
                                                       @RequestParam(defaultValue = "5") int limite) {
        return recherche.chercher(q, limite);
    }
}
