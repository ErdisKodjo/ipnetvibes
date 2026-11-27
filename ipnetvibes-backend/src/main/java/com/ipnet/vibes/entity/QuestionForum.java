package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "question_forum")
public class QuestionForum extends BaseEntity {

    @Column(name = "cours_id", nullable = false)
    private UUID coursId;

    @Column(name = "auteur_id", nullable = false)
    private UUID auteurId;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(nullable = false, length = 4000)
    private String texte;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    protected QuestionForum() {
    }

    public QuestionForum(UUID coursId, UUID auteurId, String titre, String texte, Instant creeLe) {
        this.coursId = coursId;
        this.auteurId = auteurId;
        this.titre = titre;
        this.texte = texte;
        this.creeLe = creeLe;
    }

    public UUID getCoursId() {
        return coursId;
    }

    public UUID getAuteurId() {
        return auteurId;
    }

    public String getTitre() {
        return titre;
    }

    public String getTexte() {
        return texte;
    }

    public Instant getCreeLe() {
        return creeLe;
    }
}
