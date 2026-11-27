package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "filiere")
public class Filiere extends BaseEntity {

    @Column(nullable = false, length = 120)
    private String nom;

    @Column(nullable = false, length = 80)
    private String niveau;

    protected Filiere() {
    }

    public Filiere(String nom, String niveau) {
        this.nom = nom;
        this.niveau = niveau;
    }


    public String getNom() {
        return nom;
    }

    public String getNiveau() {
        return niveau;
    }
}
