package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "groupe")
public class Groupe extends BaseEntity {

    @Column(nullable = false, length = 120)
    private String nom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "filiere_id", referencedColumnName = "public_id")
    private Filiere filiere;

    protected Groupe() {
    }

    public Groupe(String nom, Filiere filiere) {
        this.nom = nom;
        this.filiere = filiere;
    }


    public String getNom() {
        return nom;
    }

    public Filiere getFiliere() {
        return filiere;
    }
}
