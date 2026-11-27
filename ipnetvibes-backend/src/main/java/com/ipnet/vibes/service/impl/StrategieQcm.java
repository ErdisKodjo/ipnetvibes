package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.StrategieQuestion;

import tools.jackson.databind.JsonNode;
import com.ipnet.vibes.entity.TypeQuestion;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StrategieQcm implements StrategieQuestion {

    @Override
    public TypeQuestion type() {
        return TypeQuestion.QCM;
    }

    @Override
    public BigDecimal noter(JsonNode contenu, JsonNode reponse, BigDecimal bareme) {
        if (reponse != null && reponse.path("index").asInt(-1) == contenu.path("bonneReponse").asInt(-2)) {
            return bareme;
        }
        return BigDecimal.ZERO;
    }
}
