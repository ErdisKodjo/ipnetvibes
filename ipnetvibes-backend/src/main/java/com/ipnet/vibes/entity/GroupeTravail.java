package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(name = "groupe_travail", uniqueConstraints = @UniqueConstraint(columnNames = {"cours_id", "nom"}))
public class GroupeTravail extends BaseEntity {

    @Column(name = "cours_id", nullable = false)
    private UUID coursId;

    @Column(nullable = false, length = 120)
    private String nom;

    protected GroupeTravail() {
    }

    public GroupeTravail(UUID coursId, String nom) {
        this.coursId = coursId;
        this.nom = nom;
    }

    public UUID getCoursId() {
        return coursId;
    }

    public String getNom() {
        return nom;
    }
}
