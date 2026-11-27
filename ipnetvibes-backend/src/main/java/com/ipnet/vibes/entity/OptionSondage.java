package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "option_sondage")
public class OptionSondage extends BaseEntity {

    @Column(name = "sondage_id", nullable = false)
    private UUID sondageId;

    @Column(nullable = false, length = 160)
    private String libelle;

    @Column(nullable = false)
    private int ordre;

    protected OptionSondage() {
    }

    public OptionSondage(UUID sondageId, String libelle, int ordre) {
        this.sondageId = sondageId;
        this.libelle = libelle;
        this.ordre = ordre;
    }

    public UUID getSondageId() {
        return sondageId;
    }

    public String getLibelle() {
        return libelle;
    }

    public int getOrdre() {
        return ordre;
    }
}
