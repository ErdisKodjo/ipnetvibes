package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.CommandeModeration;

import com.ipnet.vibes.repository.MessageRepository;
import com.ipnet.vibes.entity.TypeCible;
import com.ipnet.vibes.entity.TypeSanction;
import com.ipnet.vibes.repository.CommentaireRepository;
import com.ipnet.vibes.repository.MediaPublicationRepository;
import com.ipnet.vibes.repository.PublicationRepository;
import com.ipnet.vibes.service.interfaces.CacheLectures;
import com.ipnet.vibes.repository.ReactionRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class SupprimerContenu implements CommandeModeration {

    private final PublicationRepository publications;
    private final CommentaireRepository commentaires;
    private final ReactionRepository reactions;
    private final MediaPublicationRepository medias;
    private final MessageRepository messages;
    private final CacheLectures cache;

    public SupprimerContenu(PublicationRepository publications, CommentaireRepository commentaires,
                            ReactionRepository reactions, MediaPublicationRepository medias, MessageRepository messages,
                            CacheLectures cache) {
        this.publications = publications;
        this.commentaires = commentaires;
        this.reactions = reactions;
        this.medias = medias;
        this.messages = messages;
        this.cache = cache;
    }

    @Override
    public TypeSanction type() {
        return TypeSanction.SUPPRIMER;
    }

    @Override
    public void executer(Cible cible, Instant fin) {
        if (cible.type() == TypeCible.PUBLICATION) {
            reactions.deleteByPublicationId(cible.id());
            medias.deleteByPublicationId(cible.id());
            commentaires.deleteReponses(cible.id());
            commentaires.deleteByPublicationId(cible.id());
            publications.deleteByPublicId(cible.id());
            cache.invalider("fil");
        } else if (cible.type() == TypeCible.COMMENTAIRE) {
            commentaires.deleteByParentId(cible.id());
            commentaires.deleteByPublicId(cible.id());
        } else {
            messages.deleteByPublicId(cible.id());
        }
    }
}
