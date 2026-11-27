package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rendu")
public class Rendu extends BaseEntity {

    @Column(name = "devoir_id", nullable = false)
    private UUID devoirId;

    @Column(name = "etudiant_id", nullable = false)
    private UUID etudiantId;

    @Column(name = "nom_fichier", nullable = false)
    private String nomFichier;

    @Column(name = "cle_stockage", nullable = false, length = 400)
    private String cleStockage;

    @Column(name = "date_rendu", nullable = false)
    private Instant dateRendu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutRendu statut;

    protected Rendu() {
    }

    public Rendu(UUID devoirId, UUID etudiantId, String nomFichier, String cleStockage,
                 Instant dateRendu, StatutRendu statut) {
        this.devoirId = devoirId;
        this.etudiantId = etudiantId;
        this.nomFichier = nomFichier;
        this.cleStockage = cleStockage;
        this.dateRendu = dateRendu;
        this.statut = statut;
    }


    public UUID getDevoirId() {
        return devoirId;
    }

    public UUID getEtudiantId() {
        return etudiantId;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public String getCleStockage() {
        return cleStockage;
    }

    public Instant getDateRendu() {
        return dateRendu;
    }

    public StatutRendu getStatut() {
        return statut;
    }

    public void remplacer(String nomFichier, String cleStockage, Instant dateRendu, StatutRendu statut) {
        this.nomFichier = nomFichier;
        this.cleStockage = cleStockage;
        this.dateRendu = dateRendu;
        this.statut = statut;
    }

    public void corriger() {
        this.statut = StatutRendu.CORRIGE;
    }
}
