package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Commentaire;
import com.ipnet.vibes.entity.MediaPublication;
import com.ipnet.vibes.entity.Publication;
import com.ipnet.vibes.entity.Reaction;
import com.ipnet.vibes.entity.TypeReaction;
import com.ipnet.vibes.entity.Visibilite;
import org.springframework.data.domain.Page;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PublicationService {

    Publication publier(String texte, Visibilite visibilite);
    Publication exigerLecture(UUID publicationId);
    Page<Publication> fil(int page, int taille);

    /**
     * A4 — fil paginé par curseur (keyset). Le client transmet le couple
     * (date de création, identifiant) du dernier élément reçu, ou rien pour
     * la première page. Le tri (creeLe desc, publicId desc) est stable :
     * une publication qui arrive pendant la lecture n'est ni sautée ni
     * répétée.
     */
    List<Publication> filCurseur(Instant curseurDate, UUID curseurId, int taille, String hashtag);

    /**
     * A5 — l'auteur corrige sa publication dans les 15 minutes qui suivent
     * sa publication (ou sa dernière modification). Le contenu est remplacé
     * et l'horodatage de modification devient visible dans le fil.
     */
    Publication modifier(UUID publicationId, String texte);
    Commentaire commenter(UUID publicationId, UUID parentId, String texte);
    java.util.List<Commentaire> commentaires(UUID publicationId);
    Reaction reagir(UUID publicationId, TypeReaction type);
    void retirerReaction(UUID publicationId);
    MediaPublication joindre(UUID publicationId, String nom, String typeMime, byte[] contenu);

    /** A7 — contenu de la miniature du média (640 px), ou MINIATURE_ABSENTE. */
    byte[] miniature(MediaPublication media);
    List<MediaPublication> medias(UUID publicationId);
    MediaPublication media(UUID mediaId);
    byte[] contenu(MediaPublication media);
}
