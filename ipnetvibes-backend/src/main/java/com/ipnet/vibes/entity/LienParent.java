package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(name = "lien_parent", uniqueConstraints = @UniqueConstraint(columnNames = {"parent_id", "etudiant_id"}))
public class LienParent extends BaseEntity {

    @Column(name = "parent_id", nullable = false)
    private UUID parentId;

    @Column(name = "etudiant_id", nullable = false)
    private UUID etudiantId;

    protected LienParent() {
    }

    public LienParent(UUID parentId, UUID etudiantId) {
        this.parentId = parentId;
        this.etudiantId = etudiantId;
    }

    public UUID getParentId() {
        return parentId;
    }

    public UUID getEtudiantId() {
        return etudiantId;
    }
}
