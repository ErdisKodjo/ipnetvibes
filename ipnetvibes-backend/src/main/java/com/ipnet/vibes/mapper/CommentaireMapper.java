package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Commentaire;
import com.ipnet.vibes.dto.response.CommentaireResponse;

public final class CommentaireMapper {

    private CommentaireMapper() {
    }

    public static CommentaireResponse from(Commentaire commentaire) {
        return new CommentaireResponse(commentaire.getPublicId(), commentaire.getAuteurId(), commentaire.getParentId(), commentaire.getTexte());
    }
}
