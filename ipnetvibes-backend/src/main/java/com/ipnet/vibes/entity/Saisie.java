package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "saisie", uniqueConstraints = @UniqueConstraint(columnNames = {"conversation_id", "utilisateur_id"}))
public class Saisie extends BaseEntity {

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Column(name = "utilisateur_id", nullable = false)
    private UUID utilisateurId;

    @Column(nullable = false)
    private Instant jusqua;

    protected Saisie() {
    }

    public Saisie(UUID conversationId, UUID utilisateurId, Instant jusqua) {
        this.conversationId = conversationId;
        this.utilisateurId = utilisateurId;
        this.jusqua = jusqua;
    }

    public UUID getUtilisateurId() {
        return utilisateurId;
    }

    public Instant getJusqua() {
        return jusqua;
    }

    public void prolonger(Instant jusqua) {
        this.jusqua = jusqua;
    }
}
