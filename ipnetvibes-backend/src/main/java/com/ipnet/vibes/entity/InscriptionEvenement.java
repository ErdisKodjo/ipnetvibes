package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(name = "inscription_evenement", uniqueConstraints = @UniqueConstraint(columnNames = {"evenement_id", "participant_id"}))
public class InscriptionEvenement extends BaseEntity {

    @Column(name = "evenement_id", nullable = false)
    private UUID evenementId;

    @Column(name = "participant_id", nullable = false)
    private UUID participantId;

    protected InscriptionEvenement() {
    }

    public InscriptionEvenement(UUID evenementId, UUID participantId) {
        this.evenementId = evenementId;
        this.participantId = participantId;
    }

    public UUID getParticipantId() {
        return participantId;
    }
}
