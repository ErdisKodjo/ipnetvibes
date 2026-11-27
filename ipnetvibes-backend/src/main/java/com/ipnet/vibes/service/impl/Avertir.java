package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.CommandeModeration;

import com.ipnet.vibes.entity.TypeSanction;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class Avertir implements CommandeModeration {

    @Override
    public TypeSanction type() {
        return TypeSanction.AVERTIR;
    }

    @Override
    public void executer(Cible cible, Instant fin) {
    }
}
