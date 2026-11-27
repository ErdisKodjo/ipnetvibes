package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification")
public class Notification extends BaseEntity {

    @Column(name = "destinataire_id", nullable = false)
    private UUID destinataireId;

    @Column(name = "type_notification", nullable = false, length = 40)
    private String type;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(nullable = false, length = 2000)
    private String corps;

    @Column(nullable = false)
    private boolean lue;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    protected Notification() {
    }

    public Notification(UUID destinataireId, String type, String titre, String corps, Instant creeLe) {
        this.destinataireId = destinataireId;
        this.type = type;
        this.titre = titre;
        this.corps = corps;
        this.lue = false;
        this.creeLe = creeLe;
    }


    public UUID getDestinataireId() {
        return destinataireId;
    }

    public String getType() {
        return type;
    }

    public String getTitre() {
        return titre;
    }

    public String getCorps() {
        return corps;
    }

    public boolean isLue() {
        return lue;
    }

    public Instant getCreeLe() {
        return creeLe;
    }

    public void marquerLue() {
        this.lue = true;
    }
}
