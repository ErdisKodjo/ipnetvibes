package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.StrategieQuestion;

import tools.jackson.databind.JsonNode;
import com.ipnet.vibes.entity.TypeQuestion;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StrategieTrous implements StrategieQuestion {

    private final StrategieTexte texte = new StrategieTexte();

    @Override
    public TypeQuestion type() {
        return TypeQuestion.TROUS;
    }

    @Override
    public BigDecimal noter(JsonNode contenu, JsonNode reponse, BigDecimal bareme) {
        return texte.noter(contenu, reponse, bareme);
    }
}
