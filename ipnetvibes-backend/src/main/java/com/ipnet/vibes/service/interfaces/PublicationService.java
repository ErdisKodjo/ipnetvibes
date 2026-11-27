package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Commentaire;
import com.ipnet.vibes.entity.MediaPublication;
import com.ipnet.vibes.entity.Publication;
import com.ipnet.vibes.entity.Reaction;
import com.ipnet.vibes.entity.TypeReaction;
import com.ipnet.vibes.entity.Visibilite;
import org.springframework.data.domain.Page;
import java.util.List;
import java.util.UUID;

public interface PublicationService {

    Publication publier(String texte, Visibilite visibilite);
    Publication exigerLecture(UUID publicationId);
    Page<Publication> fil(int page, int taille);
    Commentaire commenter(UUID publicationId, UUID parentId, String texte);
    java.util.List<Commentaire> commentaires(UUID publicationId);
    Reaction reagir(UUID publicationId, TypeReaction type);
    void retirerReaction(UUID publicationId);
    MediaPublication joindre(UUID publicationId, String nom, String typeMime, byte[] contenu);
    List<MediaPublication> medias(UUID publicationId);
    MediaPublication media(UUID mediaId);
    byte[] contenu(MediaPublication media);
}
