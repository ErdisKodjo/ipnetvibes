package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "publication")
public class Publication extends BaseEntity {

    @Column(name = "auteur_id", nullable = false)
    private UUID auteurId;

    @Column(nullable = false, length = 4000)
    private String contenu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibilite visibilite;

    @Column(name = "filiere_id")
    private UUID filiereId;

    @Column(name = "groupe_id")
    private UUID groupeId;

    @Column(name = "club_id")
    private UUID clubId;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    /** A5 — date de la dernière édition, null tant que la publication n'a pas été modifiée. */
    @Column(name = "modifie_le")
    private Instant modifieLe;

    protected Publication() {
    }

    public Publication(UUID auteurId, String contenu, Visibilite visibilite, UUID filiereId, UUID groupeId, Instant creeLe) {
        this(auteurId, contenu, visibilite, filiereId, groupeId, null, creeLe);
    }

    public Publication(UUID auteurId, String contenu, Visibilite visibilite, UUID filiereId, UUID groupeId,
                       UUID clubId, Instant creeLe) {
        this.auteurId = auteurId;
        this.contenu = contenu;
        this.visibilite = visibilite;
        this.filiereId = filiereId;
        this.groupeId = groupeId;
        this.clubId = clubId;
        this.creeLe = creeLe;
    }


    public UUID getAuteurId() {
        return auteurId;
    }

    public String getContenu() {
        return contenu;
    }

    public Visibilite getVisibilite() {
        return visibilite;
    }

    public UUID getFiliereId() {
        return filiereId;
    }

    public UUID getGroupeId() {
        return groupeId;
    }

    public UUID getClubId() {
        return clubId;
    }

    public Instant getCreeLe() {
        return creeLe;
    }

    public Instant getModifieLe() {
        return modifieLe;
    }

    /**
     * A5 — l'auteur peut corriger sa publication pendant une courte fenêtre
     * après publication ; l'horodatage de modification reste ensuite visible.
     */
    public boolean encoreEditable(Instant maintenant, java.time.Duration fenetre) {
        return modifieLe == null
                ? maintenant.isBefore(creeLe.plus(fenetre))
                : maintenant.isBefore(modifieLe.plus(fenetre));
    }

    public void modifier(String nouveauContenu, Instant maintenant) {
        this.contenu = nouveauContenu;
        this.modifieLe = maintenant;
    }

    public boolean visiblePar(UUID lecteurId, UUID filiereLecteur, UUID groupeLecteur) {
        if (auteurId.equals(lecteurId) || visibilite == Visibilite.ETABLISSEMENT) {
            return true;
        }
        if (visibilite == Visibilite.FILIERE) {
            return filiereId != null && filiereId.equals(filiereLecteur);
        }
        if (visibilite == Visibilite.GROUPE) {
            return groupeId != null && groupeId.equals(groupeLecteur);
        }
        return false;
    }
}
