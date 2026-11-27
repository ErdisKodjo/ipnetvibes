package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "cours")
public class Cours extends BaseEntity {

    @Column(nullable = false, length = 160)
    private String nom;

    @Column(nullable = false, length = 40)
    private String code;

    @Column(name = "filiere_id", nullable = false)
    private UUID filiereId;

    @Column(name = "enseignant_id", nullable = false)
    private UUID enseignantId;

    @Column(nullable = false, length = 20)
    private String annee;

    protected Cours() {
    }

    public Cours(String nom, String code, UUID filiereId, UUID enseignantId, String annee) {
        this.nom = nom;
        this.code = code;
        this.filiereId = filiereId;
        this.enseignantId = enseignantId;
        this.annee = annee;
    }


    public String getNom() {
        return nom;
    }

    public String getCode() {
        return code;
    }

    public UUID getFiliereId() {
        return filiereId;
    }

    public UUID getEnseignantId() {
        return enseignantId;
    }

    public String getAnnee() {
        return annee;
    }
}
