package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(name = "membre_club", uniqueConstraints = @UniqueConstraint(columnNames = {"club_id", "utilisateur_id"}))
public class MembreClub extends BaseEntity {

    @Column(name = "club_id", nullable = false)
    private UUID clubId;

    @Column(name = "utilisateur_id", nullable = false)
    private UUID utilisateurId;

    protected MembreClub() {
    }

    public MembreClub(UUID clubId, UUID utilisateurId) {
        this.clubId = clubId;
        this.utilisateurId = utilisateurId;
    }

    public UUID getClubId() {
        return clubId;
    }

    public UUID getUtilisateurId() {
        return utilisateurId;
    }
}
