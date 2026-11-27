package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "invitation")
public class Invitation extends BaseEntity {

    @Column(nullable = false, length = 180)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RoleUtilisateur role;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "filiere_id")
    private UUID filiereId;

    @Column(name = "groupe_id")
    private UUID groupeId;

    @Column(name = "expire_le", nullable = false)
    private Instant expireLe;

    @Column(name = "utilisee_le")
    private Instant utiliseeLe;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    protected Invitation() {
    }

    public Invitation(String email, RoleUtilisateur role, String tokenHash,
                      UUID filiereId, UUID groupeId, Instant creeLe, Instant expireLe) {
        this.email = email.toLowerCase();
        this.role = role;
        this.tokenHash = tokenHash;
        this.filiereId = filiereId;
        this.groupeId = groupeId;
        this.creeLe = creeLe;
        this.expireLe = expireLe;
    }


    public String getEmail() {
        return email;
    }

    public RoleUtilisateur getRole() {
        return role;
    }

    public UUID getFiliereId() {
        return filiereId;
    }

    public UUID getGroupeId() {
        return groupeId;
    }

    public Instant getExpireLe() {
        return expireLe;
    }

    public boolean utilisable(Instant maintenant) {
        return utiliseeLe == null && expireLe.isAfter(maintenant);
    }

    public void marquerUtilisee(Instant maintenant) {
        this.utiliseeLe = maintenant;
    }
}
