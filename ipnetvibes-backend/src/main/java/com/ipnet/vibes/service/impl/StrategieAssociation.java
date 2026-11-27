package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.StrategieQuestion;

import tools.jackson.databind.JsonNode;
import com.ipnet.vibes.entity.TypeQuestion;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Component
public class StrategieAssociation implements StrategieQuestion {

    @Override
    public TypeQuestion type() {
        return TypeQuestion.ASSOCIATION;
    }

    @Override
    public BigDecimal noter(JsonNode contenu, JsonNode reponse, BigDecimal bareme) {
        Set<String> attendues = paires(contenu.path("paires"));
        Set<String> saisies = paires(reponse == null ? null : reponse.path("paires"));
        return attendues.equals(saisies) ? bareme : BigDecimal.ZERO;
    }

    private Set<String> paires(JsonNode noeud) {
        Set<String> resultat = new HashSet<>();
        if (noeud == null || !noeud.isArray()) {
            return resultat;
        }
        noeud.forEach(paire -> resultat.add(paire.path("gauche").asText() + "->" + paire.path("droite").asText()));
        return resultat;
    }
}
