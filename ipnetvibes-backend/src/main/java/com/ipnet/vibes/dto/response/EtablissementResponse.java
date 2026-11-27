package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record EtablissementResponse(UUID publicId, String nom, String fuseau, String annee) {
}
