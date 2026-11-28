package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "evenement")
public class Evenement extends BaseEntity {

    @Column(name = "organisateur_id", nullable = false)
    private UUID organisateurId;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(nullable = false, length = 4000)
    private String description;

    @Column(nullable = false, length = 160)
    private String lieu;

    @Column(nullable = false)
    private Instant debut;

    @Column(nullable = false)
    private Instant fin;

    @Column(nullable = false)
    private int capacite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutEvenement statut;

    @Column(name = "rappel_envoye", nullable = false)
    private boolean rappelEnvoye;

    protected Evenement() {
    }

    public Evenement(UUID organisateurId, String titre, String description, String lieu,
                     Instant debut, Instant fin, int capacite) {
        this.organisateurId = organisateurId;
        this.titre = titre;
        this.description = description;
        this.lieu = lieu;
        this.debut = debut;
        this.fin = fin;
        this.capacite = capacite;
        this.statut = StatutEvenement.BROUILLON;
        this.rappelEnvoye = false;
    }


    public UUID getOrganisateurId() {
        return organisateurId;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getLieu() {
        return lieu;
    }

    public Instant getDebut() {
        return debut;
    }

    public Instant getFin() {
        return fin;
    }

    public int getCapacite() {
        return capacite;
    }

    public StatutEvenement getStatut() {
        return statut;
    }

    public boolean isRappelEnvoye() {
        return rappelEnvoye;
    }

    public void publier() {
        this.statut = StatutEvenement.PUBLIE;
    }

    public void terminer() {
        this.statut = StatutEvenement.TERMINE;
    }

    public void marquerRappel() {
        this.rappelEnvoye = true;
    }
}
