package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "media")
public class MediaPublication extends BaseEntity {

    @Column(name = "publication_id", nullable = false)
    private UUID publicationId;

    @Column(name = "nom_fichier", nullable = false)
    private String nomFichier;

    @Column(name = "cle_stockage", nullable = false, length = 400)
    private String cleStockage;

    @Column(name = "type_mime", nullable = false, length = 80)
    private String typeMime;

    protected MediaPublication() {
    }

    public MediaPublication(UUID publicationId, String nomFichier, String cleStockage, String typeMime) {
        this.publicationId = publicationId;
        this.nomFichier = nomFichier;
        this.cleStockage = cleStockage;
        this.typeMime = typeMime;
    }


    public UUID getPublicationId() {
        return publicationId;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public String getCleStockage() {
        return cleStockage;
    }

    public String getTypeMime() {
        return typeMime;
    }
}
