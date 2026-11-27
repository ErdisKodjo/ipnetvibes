package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "journal_audit")
public class EntreeAudit extends BaseEntity {

    @Column(name = "acteur_id")
    private UUID acteurId;

    @Column(nullable = false, length = 60)
    private String action;

    @Column(nullable = false, length = 60)
    private String entite;

    @Column(length = 80)
    private String reference;

    @Column(length = 64)
    private String ip;

    @Column(name = "date_action", nullable = false)
    private Instant dateAction;

    protected EntreeAudit() {
    }

    public EntreeAudit(UUID acteurId, String action, String entite, String reference, String ip, Instant dateAction) {
        this.acteurId = acteurId;
        this.action = action;
        this.entite = entite;
        this.reference = reference;
        this.ip = ip;
        this.dateAction = dateAction;
    }

    public UUID getActeurId() {
        return acteurId;
    }

    public String getAction() {
        return action;
    }

    public String getEntite() {
        return entite;
    }

    public String getReference() {
        return reference;
    }

    public String getIp() {
        return ip;
    }

    public Instant getDateAction() {
        return dateAction;
    }
}
