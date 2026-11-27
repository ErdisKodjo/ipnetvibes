package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "preference_notification")
public class PreferenceNotification extends BaseEntity {

    @Column(name = "utilisateur_id", nullable = false, unique = true)
    private UUID utilisateurId;

    @Column(nullable = false)
    private boolean email;

    @Column(nullable = false)
    private boolean push;

    @Column(nullable = false)
    private boolean digest;

    protected PreferenceNotification() {
    }

    public PreferenceNotification(UUID utilisateurId, boolean email, boolean push, boolean digest) {
        this.utilisateurId = utilisateurId;
        this.email = email;
        this.push = push;
        this.digest = digest;
    }

    public UUID getUtilisateurId() {
        return utilisateurId;
    }

    public boolean isEmail() {
        return email;
    }

    public boolean isPush() {
        return push;
    }

    public boolean isDigest() {
        return digest;
    }

    public void remplacer(boolean email, boolean push, boolean digest) {
        this.email = email;
        this.push = push;
        this.digest = digest;
    }
}
