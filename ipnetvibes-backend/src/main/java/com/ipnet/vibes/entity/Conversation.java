package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "conversation")
public class Conversation extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "type_conversation", nullable = false, length = 20)
    private TypeConversation type;

    @Column(length = 160)
    private String titre;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    @Column(name = "maj_le", nullable = false)
    private Instant majLe;

    protected Conversation() {
    }

    public Conversation(TypeConversation type, String titre, Instant creeLe) {
        this.type = type;
        this.titre = titre;
        this.creeLe = creeLe;
        this.majLe = creeLe;
    }


    public TypeConversation getType() {
        return type;
    }

    public String getTitre() {
        return titre;
    }

    public Instant getMajLe() {
        return majLe;
    }

    public void toucher(Instant instant) {
        this.majLe = instant;
    }
}
