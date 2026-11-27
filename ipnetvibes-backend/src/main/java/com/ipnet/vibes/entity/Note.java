package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "note")
public class Note extends BaseEntity {

    @Column(name = "cours_id", nullable = false)
    private UUID coursId;

    @Column(name = "etudiant_id", nullable = false)
    private UUID etudiantId;

    @Column(name = "devoir_id")
    private UUID devoirId;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal valeur;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal bareme;

    @Column(length = 2000)
    private String appreciation;

    @Column(nullable = false)
    private boolean publiee;

    @Column(name = "date_saisie", nullable = false)
    private Instant dateSaisie;

    protected Note() {
    }

    public Note(UUID coursId, UUID etudiantId, UUID devoirId, BigDecimal valeur, BigDecimal bareme,
                String appreciation, Instant dateSaisie) {
        this.coursId = coursId;
        this.etudiantId = etudiantId;
        this.devoirId = devoirId;
        this.valeur = valeur;
        this.bareme = bareme;
        this.appreciation = appreciation;
        this.publiee = false;
        this.dateSaisie = dateSaisie;
    }


    public UUID getCoursId() {
        return coursId;
    }

    public UUID getEtudiantId() {
        return etudiantId;
    }

    public UUID getDevoirId() {
        return devoirId;
    }

    public BigDecimal getValeur() {
        return valeur;
    }

    public BigDecimal getBareme() {
        return bareme;
    }

    public String getAppreciation() {
        return appreciation;
    }

    public boolean isPubliee() {
        return publiee;
    }

    public void publier() {
        this.publiee = true;
    }
}
