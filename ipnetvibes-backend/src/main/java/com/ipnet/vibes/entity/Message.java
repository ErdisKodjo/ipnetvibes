package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "message")
public class Message extends BaseEntity {

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Column(name = "auteur_id", nullable = false)
    private UUID auteurId;

    @Column(length = 4000)
    private String texte;

    @Column(name = "nom_fichier")
    private String nomFichier;

    @Column(name = "cle_stockage", length = 400)
    private String cleStockage;

    @Column(name = "envoye_le", nullable = false)
    private Instant envoyeLe;

    protected Message() {
    }

    public Message(UUID conversationId, UUID auteurId, String texte, String nomFichier, String cleStockage, Instant envoyeLe) {
        this.conversationId = conversationId;
        this.auteurId = auteurId;
        this.texte = texte;
        this.nomFichier = nomFichier;
        this.cleStockage = cleStockage;
        this.envoyeLe = envoyeLe;
    }


    public UUID getConversationId() {
        return conversationId;
    }

    public UUID getAuteurId() {
        return auteurId;
    }

    public String getTexte() {
        return texte;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public String getCleStockage() {
        return cleStockage;
    }

    public Instant getEnvoyeLe() {
        return envoyeLe;
    }
}
