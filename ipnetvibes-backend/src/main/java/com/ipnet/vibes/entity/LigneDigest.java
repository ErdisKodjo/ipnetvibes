package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "digest_en_attente")
public class LigneDigest extends BaseEntity {

    @Column(name = "destinataire_id", nullable = false)
    private UUID destinataireId;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(nullable = false, length = 2000)
    private String corps;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    protected LigneDigest() {
    }

    public LigneDigest(UUID destinataireId, String titre, String corps, Instant creeLe) {
        this.destinataireId = destinataireId;
        this.titre = titre;
        this.corps = corps;
        this.creeLe = creeLe;
    }

    public UUID getDestinataireId() {
        return destinataireId;
    }

    public String getTitre() {
        return titre;
    }

    public String getCorps() {
        return corps;
    }
}
