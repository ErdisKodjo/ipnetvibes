package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sanction")
public class Sanction extends BaseEntity {

    @Column(name = "signalement_id", nullable = false)
    private UUID signalementId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_sanction", nullable = false, length = 32)
    private TypeSanction type;

    @Column(nullable = false)
    private Instant debut;

    private Instant fin;

    @Column(length = 2000)
    private String detail;

    protected Sanction() {
    }

    public Sanction(UUID signalementId, TypeSanction type, Instant debut, Instant fin, String detail) {
        this.signalementId = signalementId;
        this.type = type;
        this.debut = debut;
        this.fin = fin;
        this.detail = detail;
    }


    public TypeSanction getType() {
        return type;
    }

    public Instant getDebut() {
        return debut;
    }

    public Instant getFin() {
        return fin;
    }
}
