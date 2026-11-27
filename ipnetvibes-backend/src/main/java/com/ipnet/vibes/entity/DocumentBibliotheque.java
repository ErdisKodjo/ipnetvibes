package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "document_bibliotheque")
public class DocumentBibliotheque extends BaseEntity {

    @Column(name = "filiere_id", nullable = false)
    private UUID filiereId;

    @Column(name = "auteur_id", nullable = false)
    private UUID auteurId;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(name = "nom_fichier", nullable = false)
    private String nomFichier;

    @Column(name = "cle_stockage", nullable = false, length = 400)
    private String cleStockage;

    protected DocumentBibliotheque() {
    }

    public DocumentBibliotheque(UUID filiereId, UUID auteurId, String titre, String nomFichier, String cleStockage) {
        this.filiereId = filiereId;
        this.auteurId = auteurId;
        this.titre = titre;
        this.nomFichier = nomFichier;
        this.cleStockage = cleStockage;
    }

    public UUID getFiliereId() {
        return filiereId;
    }

    public UUID getAuteurId() {
        return auteurId;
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
