package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.StrategieQuestion;

import tools.jackson.databind.JsonNode;
import com.ipnet.vibes.entity.TypeQuestion;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StrategieTexte implements StrategieQuestion {

    private final TypeQuestion type;

    public StrategieTexte() {
        this.type = TypeQuestion.COURTE;
    }

    @Override
    public TypeQuestion type() {
        return type;
    }

    @Override
    public BigDecimal noter(JsonNode contenu, JsonNode reponse, BigDecimal bareme) {
        String attendu = contenu.path("attendue").asText("").trim();
        String saisi = reponse == null ? "" : reponse.path("texte").asText("").trim();
        return attendu.equalsIgnoreCase(saisi) ? bareme : BigDecimal.ZERO;
    }
}
