package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record DocumentBibliothequeResponse(UUID publicId, String titre, String nomFichier) {
}
