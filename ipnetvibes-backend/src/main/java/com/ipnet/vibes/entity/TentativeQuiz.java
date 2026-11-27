package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tentative")
public class TentativeQuiz extends BaseEntity {

    @Column(name = "quiz_id", nullable = false)
    private UUID quizId;

    @Column(name = "etudiant_id", nullable = false)
    private UUID etudiantId;

    @Column(name = "reponses_json", nullable = false, length = 4000)
    private String reponsesJson;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal score;

    @Column(nullable = false, length = 20)
    private String statut;

    @Column(name = "date_soumission", nullable = false)
    private Instant dateSoumission;

    protected TentativeQuiz() {
    }

    public TentativeQuiz(UUID quizId, UUID etudiantId, String reponsesJson, BigDecimal score, Instant dateSoumission) {
        this.quizId = quizId;
        this.etudiantId = etudiantId;
        this.reponsesJson = reponsesJson;
        this.score = score;
        this.statut = "CORRIGEE";
        this.dateSoumission = dateSoumission;
    }

    public BigDecimal getScore() {
        return score;
    }

    public String getStatut() {
        return statut;
    }
}
