package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record CommentaireRequest(@NotBlank String texte, UUID parentId) {
}
