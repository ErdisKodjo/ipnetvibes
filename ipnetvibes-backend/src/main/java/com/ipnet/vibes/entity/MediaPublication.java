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

    /** A7 — clé de la miniature (640 px de large) ; null pour un non-image. */
    @Column(name = "cle_miniature", length = 400)
    private String cleMiniature;

    protected MediaPublication() {
    }

    public MediaPublication(UUID publicationId, String nomFichier, String cleStockage, String typeMime) {
        this(publicationId, nomFichier, cleStockage, typeMime, null);
    }

    public MediaPublication(UUID publicationId, String nomFichier, String cleStockage, String typeMime, String cleMiniature) {
        this.publicationId = publicationId;
        this.nomFichier = nomFichier;
        this.cleStockage = cleStockage;
        this.typeMime = typeMime;
        this.cleMiniature = cleMiniature;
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

    public String getCleMiniature() {
        return cleMiniature;
    }
}
