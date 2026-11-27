package com.ipnet.vibes.service.interfaces;

import tools.jackson.databind.JsonNode;
import com.ipnet.vibes.entity.TypeQuestion;

import java.math.BigDecimal;

public interface StrategieQuestion {

    TypeQuestion type();

    BigDecimal noter(JsonNode contenu, JsonNode reponse, BigDecimal bareme);
}
