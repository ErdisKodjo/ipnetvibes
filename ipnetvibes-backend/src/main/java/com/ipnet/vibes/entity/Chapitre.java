package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "chapitre")
public class Chapitre extends BaseEntity {

    @Column(name = "cours_id", nullable = false)
    private UUID coursId;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(name = "ordre", nullable = false)
    private int ordre;

    protected Chapitre() {
    }

    public Chapitre(UUID coursId, String titre, int ordre) {
        this.coursId = coursId;
        this.titre = titre;
        this.ordre = ordre;
    }


    public UUID getCoursId() {
        return coursId;
    }

    public String getTitre() {
        return titre;
    }

    public int getOrdre() {
        return ordre;
    }
}
