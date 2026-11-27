package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record RessourceResponse(UUID publicId, String titre, String nomFichier) {
}
