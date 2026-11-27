package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "badge")
public class Badge extends BaseEntity {

    @Column(nullable = false, unique = true, length = 80)
    private String nom;

    @Column(nullable = false, length = 300)
    private String description;

    protected Badge() {
    }

    public Badge(String nom, String description) {
        this.nom = nom;
        this.description = description;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }
}
