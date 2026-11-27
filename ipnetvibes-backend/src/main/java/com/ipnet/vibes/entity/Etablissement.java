package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "etablissement")
public class Etablissement extends BaseEntity {

    @Column(nullable = false, length = 160)
    private String nom;

    @Column(nullable = false, length = 64)
    private String fuseau;

    @Column(nullable = false, length = 20)
    private String annee;

    protected Etablissement() {
    }

    public Etablissement(String nom, String fuseau, String annee) {
        this.nom = nom;
        this.fuseau = fuseau;
        this.annee = annee;
    }

    public String getNom() {
        return nom;
    }

    public String getFuseau() {
        return fuseau;
    }

    public String getAnnee() {
        return annee;
    }

    public void remplacer(String nom, String fuseau, String annee) {
        this.nom = nom;
        this.fuseau = fuseau;
        this.annee = annee;
    }
}
