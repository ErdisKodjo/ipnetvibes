package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "story")
public class Story extends BaseEntity {

    @Column(name = "auteur_id", nullable = false)
    private UUID auteurId;

    @Column(nullable = false, length = 500)
    private String texte;

    @Column(name = "expire_le", nullable = false)
    private Instant expireLe;

    protected Story() {
    }

    public Story(UUID auteurId, String texte, Instant expireLe) {
        this.auteurId = auteurId;
        this.texte = texte;
        this.expireLe = expireLe;
    }

    public UUID getAuteurId() {
        return auteurId;
    }

    public String getTexte() {
        return texte;
    }

    public Instant getExpireLe() {
        return expireLe;
    }
}
