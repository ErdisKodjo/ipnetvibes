package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(name = "inscription_cours", uniqueConstraints = @UniqueConstraint(columnNames = {"cours_id", "etudiant_id"}))
public class InscriptionCours extends BaseEntity {

    @Column(name = "cours_id", nullable = false)
    private UUID coursId;

    @Column(name = "etudiant_id", nullable = false)
    private UUID etudiantId;

    protected InscriptionCours() {
    }

    public InscriptionCours(UUID coursId, UUID etudiantId) {
        this.coursId = coursId;
        this.etudiantId = etudiantId;
    }

    public UUID getCoursId() {
        return coursId;
    }

    public UUID getEtudiantId() {
        return etudiantId;
    }
}
