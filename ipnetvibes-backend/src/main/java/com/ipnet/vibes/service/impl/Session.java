package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.RoleUtilisateur;

public record Session(String accessToken, String refreshToken, long expiresIn, RoleUtilisateur role) {
}
