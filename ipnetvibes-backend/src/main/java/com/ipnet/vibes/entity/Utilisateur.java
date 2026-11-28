package com.ipnet.vibes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "utilisateur")
public class Utilisateur extends BaseEntity {

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 120)
    private String nom;

    @Column(nullable = false, length = 120)
    private String prenom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RoleUtilisateur role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private StatutCompte statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "filiere_id", referencedColumnName = "public_id")
    private Filiere filiere;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "groupe_id", referencedColumnName = "public_id")
    private Groupe groupe;

    @Column(name = "tentatives_echec", nullable = false)
    private int tentativesEchec;

    @Column(name = "verrouille_jusqua")
    private Instant verrouilleJusqua;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    @Column(name = "derniere_connexion")
    private Instant derniereConnexion;

    protected Utilisateur() {
    }

    public Utilisateur(String email, String passwordHash, String nom, String prenom,
                       RoleUtilisateur role, Filiere filiere, Groupe groupe, Instant creeLe) {
        this.email = email.toLowerCase();
        this.passwordHash = passwordHash;
        this.nom = nom;
        this.prenom = prenom;
        this.role = role;
        this.statut = StatutCompte.ACTIF;
        this.filiere = filiere;
        this.groupe = groupe;
        this.creeLe = creeLe;
    }


    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public RoleUtilisateur getRole() {
        return role;
    }

    public StatutCompte getStatut() {
        return statut;
    }

    public Filiere getFiliere() {
        return filiere;
    }

    public Groupe getGroupe() {
        return groupe;
    }

    public int getTentativesEchec() {
        return tentativesEchec;
    }

    public Instant getVerrouilleJusqua() {
        return verrouilleJusqua;
    }

    public Instant getCreeLe() {
        return creeLe;
    }

    public Instant getDerniereConnexion() {
        return derniereConnexion;
    }

    public void remplacerIdentite(String nom, String prenom) {
        this.nom = nom;
        this.prenom = prenom;
    }

    public void remplacerMotDePasse(String passwordHash) {
        this.passwordHash = passwordHash;
        this.tentativesEchec = 0;
        this.verrouilleJusqua = null;
    }

    public void enregistrerConnexion(Instant instant) {
        this.tentativesEchec = 0;
        this.verrouilleJusqua = null;
        this.derniereConnexion = instant;
    }

    public void retirer(String emailAnonyme, String passwordHash) {
        this.email = emailAnonyme;
        this.nom = "Compte";
        this.prenom = "Retiré";
        this.passwordHash = passwordHash;
        this.statut = StatutCompte.SUSPENDU;
        this.verrouilleJusqua = null;
    }

    /**
     * A9 — anonymisation pilotée par l'administration : l'identité disparaît
     * (« Membre supprimé »), la connexion devient impossible, mais la ligne
     * du compte demeure — l'intégrité des notes, de l'audit et des
     * publications d'autres membres repose sur ces identifiants.
     */
    public void anonymiser(String emailAnonyme, String passwordHash) {
        this.email = emailAnonyme;
        this.nom = "supprimé";
        this.prenom = "Membre";
        this.passwordHash = passwordHash;
        this.statut = StatutCompte.SUSPENDU;
        this.verrouilleJusqua = null;
        this.tentativesEchec = 0;
    }

    public void suspendre() {
        this.statut = StatutCompte.SUSPENDU;
    }

    public void activer() {
        this.statut = StatutCompte.ACTIF;
        this.verrouilleJusqua = null;
    }

    public void verrouillerJusqua(Instant instant) {
        this.verrouilleJusqua = instant;
    }

    public void enregistrerEchec(Instant maintenant, int seuil, int minutesVerrou) {
        this.tentativesEchec++;
        if (this.tentativesEchec >= seuil) {
            this.verrouilleJusqua = maintenant.plusSeconds(minutesVerrou * 60L);
            this.tentativesEchec = 0;
        }
    }
}
