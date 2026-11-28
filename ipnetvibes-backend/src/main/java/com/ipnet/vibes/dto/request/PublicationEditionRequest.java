package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * A5 — correction du texte d'une de ses publications (fenêtre de 15 minutes).
 */
public record PublicationEditionRequest(@NotBlank String texte) {
}
