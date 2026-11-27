package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sondage")
public class Sondage extends BaseEntity {

    @Column(name = "publication_id", nullable = false, unique = true)
    private UUID publicationId;

    @Column(nullable = false, length = 300)
    private String question;

    @Column(nullable = false)
    private Instant cloture;

    protected Sondage() {
    }

    public Sondage(UUID publicationId, String question, Instant cloture) {
        this.publicationId = publicationId;
        this.question = question;
        this.cloture = cloture;
    }

    public UUID getPublicationId() {
        return publicationId;
    }

    public String getQuestion() {
        return question;
    }

    public Instant getCloture() {
        return cloture;
    }
}
