package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "appareil_push")
public class AppareilPush extends BaseEntity {

    @Column(name = "utilisateur_id", nullable = false)
    private UUID utilisateurId;

    @Column(nullable = false, unique = true, length = 512)
    private String jeton;

    @Column(nullable = false, length = 20)
    private String plateforme;

    @Column(name = "derniere_vue", nullable = false)
    private Instant derniereVue;

    protected AppareilPush() {
    }

    public AppareilPush(UUID utilisateurId, String jeton, String plateforme, Instant derniereVue) {
        this.utilisateurId = utilisateurId;
        this.jeton = jeton;
        this.plateforme = plateforme;
        this.derniereVue = derniereVue;
    }

    public UUID getUtilisateurId() {
        return utilisateurId;
    }

    public String getJeton() {
        return jeton;
    }

    public String getPlateforme() {
        return plateforme;
    }

    public Instant getDerniereVue() {
        return derniereVue;
    }

    public void rattacher(UUID utilisateurId, String plateforme, Instant maintenant) {
        this.utilisateurId = utilisateurId;
        this.plateforme = plateforme;
        this.derniereVue = maintenant;
    }
}
