package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "quiz")
public class Quiz extends BaseEntity {

    @Column(name = "cours_id", nullable = false)
    private UUID coursId;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(name = "tentatives_max", nullable = false)
    private int tentativesMax;

    @Column(name = "duree_min", nullable = false)
    private int dureeMin;

    protected Quiz() {
    }

    public Quiz(UUID coursId, String titre, int tentativesMax, int dureeMin) {
        this.coursId = coursId;
        this.titre = titre;
        this.tentativesMax = tentativesMax;
        this.dureeMin = dureeMin;
    }


    public UUID getCoursId() {
        return coursId;
    }

    public String getTitre() {
        return titre;
    }

    public int getTentativesMax() {
        return tentativesMax;
    }

    public int getDureeMin() {
        return dureeMin;
    }
}
