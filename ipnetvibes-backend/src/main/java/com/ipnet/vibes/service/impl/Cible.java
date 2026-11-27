package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.TypeCible;

import java.util.UUID;

public record Cible(TypeCible type, UUID id, UUID auteurId) {
}
