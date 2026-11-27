package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "jeton_reinitialisation")
public class JetonReinitialisation extends BaseEntity {

    @Column(name = "utilisateur_id", nullable = false)
    private UUID utilisateurId;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expire_le", nullable = false)
    private Instant expireLe;

    @Column(nullable = false)
    private boolean utilise;

    protected JetonReinitialisation() {
    }

    public JetonReinitialisation(UUID utilisateurId, String tokenHash, Instant expireLe) {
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

    public boolean isUtilise() {
        return utilise;
    }

    public void consommer() {
        this.utilise = true;
    }
}
