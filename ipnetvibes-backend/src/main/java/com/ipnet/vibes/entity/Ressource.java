package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "ressource")
public class Ressource extends BaseEntity {

    @Column(name = "chapitre_id", nullable = false)
    private UUID chapitreId;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(name = "nom_fichier", nullable = false)
    private String nomFichier;

    @Column(name = "cle_stockage", nullable = false, length = 400)
    private String cleStockage;

    protected Ressource() {
    }

    public Ressource(UUID chapitreId, String titre, String nomFichier, String cleStockage) {
        this.chapitreId = chapitreId;
        this.titre = titre;
        this.nomFichier = nomFichier;
        this.cleStockage = cleStockage;
    }


    public UUID getChapitreId() {
        return chapitreId;
    }

    public String getTitre() {
        return titre;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public String getCleStockage() {
        return cleStockage;
    }
}
