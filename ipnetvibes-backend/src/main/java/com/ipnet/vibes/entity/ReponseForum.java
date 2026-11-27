package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reponse_forum")
public class ReponseForum extends BaseEntity {

    @Column(name = "question_id", nullable = false)
    private UUID questionId;

    @Column(name = "auteur_id", nullable = false)
    private UUID auteurId;

    @Column(nullable = false, length = 4000)
    private String texte;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    protected ReponseForum() {
    }

    public ReponseForum(UUID questionId, UUID auteurId, String texte, Instant creeLe) {
        this.questionId = questionId;
        this.auteurId = auteurId;
        this.texte = texte;
        this.creeLe = creeLe;
    }

    public UUID getQuestionId() {
        return questionId;
    }

    public UUID getAuteurId() {
        return auteurId;
    }

    public String getTexte() {
        return texte;
    }

    public Instant getCreeLe() {
        return creeLe;
    }
}
