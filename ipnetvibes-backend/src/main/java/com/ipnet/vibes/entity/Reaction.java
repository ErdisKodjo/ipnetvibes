package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(name = "reaction", uniqueConstraints = @UniqueConstraint(columnNames = {"publication_id", "auteur_id"}))
public class Reaction extends BaseEntity {

    @Column(name = "publication_id", nullable = false)
    private UUID publicationId;

    @Column(name = "auteur_id", nullable = false)
    private UUID auteurId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_reaction", nullable = false, length = 20)
    private TypeReaction type;

    protected Reaction() {
    }

    public Reaction(UUID publicationId, UUID auteurId, TypeReaction type) {
        this.publicationId = publicationId;
        this.auteurId = auteurId;
        this.type = type;
    }


    public UUID getAuteurId() {
        return auteurId;
    }

    public TypeReaction getType() {
        return type;
    }

    public void changer(TypeReaction type) {
        this.type = type;
    }
}
