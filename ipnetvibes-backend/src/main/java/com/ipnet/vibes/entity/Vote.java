package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(name = "vote", uniqueConstraints = @UniqueConstraint(columnNames = {"sondage_id", "auteur_id"}))
public class Vote extends BaseEntity {

    @Column(name = "sondage_id", nullable = false)
    private UUID sondageId;

    @Column(name = "option_id", nullable = false)
    private UUID optionId;

    @Column(name = "auteur_id", nullable = false)
    private UUID auteurId;

    protected Vote() {
    }

    public Vote(UUID sondageId, UUID optionId, UUID auteurId) {
        this.sondageId = sondageId;
        this.optionId = optionId;
        this.auteurId = auteurId;
    }

    public UUID getSondageId() {
        return sondageId;
    }

    public UUID getOptionId() {
        return optionId;
    }

    public UUID getAuteurId() {
        return auteurId;
    }

    public void choisir(UUID optionId) {
        this.optionId = optionId;
    }
}
