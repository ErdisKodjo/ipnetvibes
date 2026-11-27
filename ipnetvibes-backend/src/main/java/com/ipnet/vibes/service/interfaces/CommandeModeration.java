package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.service.impl.Cible;

import com.ipnet.vibes.entity.TypeSanction;

import java.time.Instant;

public interface CommandeModeration {

    TypeSanction type();

    void executer(Cible cible, Instant fin);
}
