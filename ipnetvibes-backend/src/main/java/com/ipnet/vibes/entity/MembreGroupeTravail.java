package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(name = "membre_groupe_travail", uniqueConstraints = @UniqueConstraint(columnNames = {"groupe_id", "utilisateur_id"}))
public class MembreGroupeTravail extends BaseEntity {

    @Column(name = "groupe_id", nullable = false)
    private UUID groupeId;

    @Column(name = "utilisateur_id", nullable = false)
    private UUID utilisateurId;

    protected MembreGroupeTravail() {
    }

    public MembreGroupeTravail(UUID groupeId, UUID utilisateurId) {
        this.groupeId = groupeId;
        this.utilisateurId = utilisateurId;
    }

    public UUID getGroupeId() {
        return groupeId;
    }

    public UUID getUtilisateurId() {
        return utilisateurId;
    }
}
