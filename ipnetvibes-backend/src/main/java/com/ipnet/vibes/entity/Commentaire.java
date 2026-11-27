package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "commentaire")
public class Commentaire extends BaseEntity {

    @Column(name = "publication_id", nullable = false)
    private UUID publicationId;

    @Column(name = "auteur_id", nullable = false)
    private UUID auteurId;

    @Column(name = "parent_id")
    private UUID parentId;

    @Column(nullable = false, length = 2000)
    private String texte;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    protected Commentaire() {
    }

    public Commentaire(UUID publicationId, UUID auteurId, UUID parentId, String texte, Instant creeLe) {
        this.publicationId = publicationId;
        this.auteurId = auteurId;
        this.parentId = parentId;
        this.texte = texte;
        this.creeLe = creeLe;
    }


    public UUID getPublicationId() {
        return publicationId;
    }

    public UUID getAuteurId() {
        return auteurId;
    }

    public UUID getParentId() {
        return parentId;
    }

    public String getTexte() {
        return texte;
    }

    public Instant getCreeLe() {
        return creeLe;
    }
}
