package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "absence", uniqueConstraints = @UniqueConstraint(columnNames = {"seance_id", "etudiant_id", "jour"}))
public class Absence extends BaseEntity {

    @Column(name = "seance_id", nullable = false)
    private UUID seanceId;

    @Column(name = "etudiant_id", nullable = false)
    private UUID etudiantId;

    @Column(nullable = false)
    private LocalDate jour;

    @Column(nullable = false)
    private boolean present;

    protected Absence() {
    }

    public Absence(UUID seanceId, UUID etudiantId, LocalDate jour, boolean present) {
        this.seanceId = seanceId;
        this.etudiantId = etudiantId;
        this.jour = jour;
        this.present = present;
    }

    public UUID getSeanceId() {
        return seanceId;
    }

    public UUID getEtudiantId() {
        return etudiantId;
    }

    public LocalDate getJour() {
        return jour;
    }

    public boolean isPresent() {
        return present;
    }

    public void marquer(boolean present) {
        this.present = present;
    }
}
