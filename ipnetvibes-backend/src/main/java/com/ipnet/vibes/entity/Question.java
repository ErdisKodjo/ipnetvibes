package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "question")
public class Question extends BaseEntity {

    @Column(name = "quiz_id", nullable = false)
    private UUID quizId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeQuestion type;

    @Column(nullable = false, length = 2000)
    private String enonce;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal bareme;

    @Column(name = "contenu_json", nullable = false, length = 4000)
    private String contenuJson;

    @Column(nullable = false)
    private int position;

    protected Question() {
    }

    public Question(UUID quizId, TypeQuestion type, String enonce, BigDecimal bareme,
                    String contenuJson, int position) {
        this.quizId = quizId;
        this.type = type;
        this.enonce = enonce;
        this.bareme = bareme;
        this.contenuJson = contenuJson;
        this.position = position;
    }


    public TypeQuestion getType() {
        return type;
    }

    public String getEnonce() {
        return enonce;
    }

    public BigDecimal getBareme() {
        return bareme;
    }

    public String getContenuJson() {
        return contenuJson;
    }

    public int getPosition() {
        return position;
    }
}
