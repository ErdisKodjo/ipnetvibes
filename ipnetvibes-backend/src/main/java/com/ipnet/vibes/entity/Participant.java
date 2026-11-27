package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "participant", uniqueConstraints = @UniqueConstraint(columnNames = {"conversation_id", "utilisateur_id"}))
public class Participant extends BaseEntity {

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Column(name = "utilisateur_id", nullable = false)
    private UUID utilisateurId;

    @Column(name = "dernier_lu")
    private Instant dernierLu;

    protected Participant() {
    }

    public Participant(UUID conversationId, UUID utilisateurId) {
        this.conversationId = conversationId;
        this.utilisateurId = utilisateurId;
    }

    public UUID getConversationId() {
        return conversationId;
    }

    public UUID getUtilisateurId() {
        return utilisateurId;
    }

    public Instant getDernierLu() {
        return dernierLu;
    }

    public void marquerLu(Instant instant) {
        this.dernierLu = instant;
    }
}
