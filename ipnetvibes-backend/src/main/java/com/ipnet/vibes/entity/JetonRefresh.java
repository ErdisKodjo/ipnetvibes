package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "jeton_refresh")
public class JetonRefresh extends BaseEntity {

    @Column(name = "utilisateur_id", nullable = false)
    private UUID utilisateurId;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expire_le", nullable = false)
    private Instant expireLe;

    @Column(nullable = false)
    private boolean revoque;

    protected JetonRefresh() {
    }

    public JetonRefresh(UUID utilisateurId, String tokenHash, Instant expireLe) {
        this.utilisateurId = utilisateurId;
        this.tokenHash = tokenHash;
        this.expireLe = expireLe;
    }

    public UUID getUtilisateurId() {
        return utilisateurId;
    }

    public Instant getExpireLe() {
        return expireLe;
    }

    public boolean isRevoque() {
        return revoque;
    }

    public void revoquer() {
        this.revoque = true;
    }
}
