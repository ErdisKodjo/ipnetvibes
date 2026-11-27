package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "signalement")
public class Signalement extends BaseEntity {

    @Column(name = "rapporteur_id", nullable = false)
    private UUID rapporteurId;

    @Enumerated(EnumType.STRING)
    @Column(name = "cible_type", nullable = false, length = 20)
    private TypeCible cibleType;

    @Column(name = "cible_id", nullable = false)
    private UUID cibleId;

    @Column(nullable = false, length = 2000)
    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutSignalement statut;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    protected Signalement() {
    }

    public Signalement(UUID rapporteurId, TypeCible cibleType, UUID cibleId, String motif, Instant creeLe) {
        this.rapporteurId = rapporteurId;
        this.cibleType = cibleType;
        this.cibleId = cibleId;
        this.motif = motif;
        this.statut = StatutSignalement.OUVERT;
        this.creeLe = creeLe;
    }


    public UUID getRapporteurId() {
        return rapporteurId;
    }

    public TypeCible getCibleType() {
        return cibleType;
    }

    public UUID getCibleId() {
        return cibleId;
    }

    public String getMotif() {
        return motif;
    }

    public StatutSignalement getStatut() {
        return statut;
    }

    public Instant getCreeLe() {
        return creeLe;
    }

    public void prendreEnCharge() {
        this.statut = StatutSignalement.EN_COURS;
    }

    public void traiter() {
        this.statut = StatutSignalement.TRAITE;
    }
}
