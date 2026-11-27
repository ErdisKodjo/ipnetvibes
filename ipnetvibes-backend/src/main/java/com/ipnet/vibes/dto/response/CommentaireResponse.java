package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record CommentaireResponse(UUID publicId, UUID auteurId, UUID parentId, String texte) {

}
