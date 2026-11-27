package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "seance")
public class Seance extends BaseEntity {

    @Column(name = "filiere_id", nullable = false)
    private UUID filiereId;

    @Column(name = "cours_id", nullable = false)
    private UUID coursId;

    @Column(name = "enseignant_id", nullable = false)
    private UUID enseignantId;

    @Column(nullable = false, length = 80)
    private String salle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private JourSemaine jour;

    @Column(name = "heure_debut", nullable = false)
    private LocalTime heureDebut;

    @Column(name = "heure_fin", nullable = false)
    private LocalTime heureFin;

    protected Seance() {
    }

    public Seance(UUID filiereId, UUID coursId, UUID enseignantId, String salle,
                  JourSemaine jour, LocalTime heureDebut, LocalTime heureFin) {
        this.filiereId = filiereId;
        this.coursId = coursId;
        this.enseignantId = enseignantId;
        this.salle = salle;
        this.jour = jour;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
    }


    public UUID getFiliereId() {
        return filiereId;
    }

    public UUID getCoursId() {
        return coursId;
    }

    public UUID getEnseignantId() {
        return enseignantId;
    }

    public String getSalle() {
        return salle;
    }

    public JourSemaine getJour() {
        return jour;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public LocalTime getHeureFin() {
        return heureFin;
    }
}
