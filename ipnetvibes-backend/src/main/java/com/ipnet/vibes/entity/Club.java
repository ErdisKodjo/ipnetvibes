package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "club")
public class Club extends BaseEntity {

    @Column(nullable = false, unique = true, length = 120)
    private String nom;

    @Column(nullable = false)
    private boolean prive;

    protected Club() {
    }

    public Club(String nom, boolean prive) {
        this.nom = nom;
        this.prive = prive;
    }

    public String getNom() {
        return nom;
    }

    public boolean isPrive() {
        return prive;
    }
}
