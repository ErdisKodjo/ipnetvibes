package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "devoir")
public class Devoir extends BaseEntity {

    @Column(name = "cours_id", nullable = false)
    private UUID coursId;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(nullable = false, length = 4000)
    private String consigne;

    @Column(name = "date_limite", nullable = false)
    private Instant dateLimite;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal bareme;

    @Column(name = "autorise_retard", nullable = false)
    private boolean autoriseRetard;

    protected Devoir() {
    }

    public Devoir(UUID coursId, String titre, String consigne, Instant dateLimite,
                  BigDecimal bareme, boolean autoriseRetard) {
        this.coursId = coursId;
        this.titre = titre;
        this.consigne = consigne;
        this.dateLimite = dateLimite;
        this.bareme = bareme;
        this.autoriseRetard = autoriseRetard;
    }


    public UUID getCoursId() {
        return coursId;
    }

    public String getTitre() {
        return titre;
    }

    public String getConsigne() {
        return consigne;
    }

    public Instant getDateLimite() {
        return dateLimite;
    }

    public BigDecimal getBareme() {
        return bareme;
    }

    public boolean isAutoriseRetard() {
        return autoriseRetard;
    }
}
