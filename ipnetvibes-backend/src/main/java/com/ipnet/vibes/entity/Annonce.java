package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "annonce")
public class Annonce extends BaseEntity {

    @Column(name = "auteur_id", nullable = false)
    private UUID auteurId;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(nullable = false, length = 4000)
    private String message;

    @Column(nullable = false)
    private boolean prioritaire;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_cible", length = 32)
    private RoleUtilisateur roleCible;

    @Column(name = "filiere_id")
    private UUID filiereId;

    @Column(name = "groupe_id")
    private UUID groupeId;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    protected Annonce() {
    }

    public Annonce(UUID auteurId, String titre, String message, boolean prioritaire,
                   RoleUtilisateur roleCible, UUID filiereId, UUID groupeId, Instant creeLe) {
        this.auteurId = auteurId;
        this.titre = titre;
        this.message = message;
        this.prioritaire = prioritaire;
        this.roleCible = roleCible;
        this.filiereId = filiereId;
        this.groupeId = groupeId;
        this.creeLe = creeLe;
    }


    public String getTitre() {
        return titre;
    }

    public String getMessage() {
        return message;
    }

    public boolean isPrioritaire() {
        return prioritaire;
    }

    public RoleUtilisateur getRoleCible() {
        return roleCible;
    }

    public UUID getFiliereId() {
        return filiereId;
    }

    public UUID getGroupeId() {
        return groupeId;
    }

    public Instant getCreeLe() {
        return creeLe;
    }
}
