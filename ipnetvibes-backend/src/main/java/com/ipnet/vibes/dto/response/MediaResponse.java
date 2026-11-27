package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record MediaResponse(UUID publicId, String nomFichier, String typeMime) {
}
