package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(name = "badge_obtenu", uniqueConstraints = @UniqueConstraint(columnNames = {"badge_id", "utilisateur_id"}))
public class BadgeObtenu extends BaseEntity {

    @Column(name = "badge_id", nullable = false)
    private UUID badgeId;

    @Column(name = "utilisateur_id", nullable = false)
    private UUID utilisateurId;

    protected BadgeObtenu() {
    }

    public BadgeObtenu(UUID badgeId, UUID utilisateurId) {
        this.badgeId = badgeId;
        this.utilisateurId = utilisateurId;
    }

    public UUID getBadgeId() {
        return badgeId;
    }

    public UUID getUtilisateurId() {
        return utilisateurId;
    }
}
