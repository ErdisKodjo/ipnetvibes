package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.ProfilService;

import com.ipnet.vibes.entity.StatutCompte;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProfilServiceImpl implements ProfilService {

    private final UtilisateurRepository utilisateurs;

    public ProfilServiceImpl(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Transactional(readOnly = true)
    public ProfilService.Profil courant() {
        String subject = SecurityContextHolder.getContext().getAuthentication().getName();
        Utilisateur utilisateur = utilisateurs.findByPublicId(UUID.fromString(subject))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALIDE", "Session expirée ou révoquée"));
        UUID filiereId = utilisateur.getFiliere() == null ? null : utilisateur.getFiliere().getPublicId();
        return new ProfilService.Profil(
                utilisateur.getPublicId(),
                utilisateur.getEmail(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getRole().name(),
                filiereId
        );
    }

    @Transactional
    public ProfilService.Profil modifier(String nom, String prenom) {
        String subject = SecurityContextHolder.getContext().getAuthentication().getName();
        Utilisateur utilisateur = utilisateurs.findByPublicId(UUID.fromString(subject))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALIDE", "Session expirée ou révoquée"));
        utilisateur.remplacerIdentite(nom.trim(), prenom.trim());
        UUID filiereId = utilisateur.getFiliere() == null ? null : utilisateur.getFiliere().getPublicId();
        return new ProfilService.Profil(utilisateur.getPublicId(), utilisateur.getEmail(), utilisateur.getNom(),
                utilisateur.getPrenom(), utilisateur.getRole().name(), filiereId);
    }

    @Transactional(readOnly = true)
    public ProfilService.Annuaire parEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "EMAIL_INVALIDE", "Indiquez un e-mail");
        }
        Utilisateur utilisateur = utilisateurs.findByEmail(email.trim().toLowerCase())
                .filter(personne -> personne.getStatut() == StatutCompte.ACTIF)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PERSONNE_INTROUVABLE", "Aucune personne active avec cet e-mail"));
        return new ProfilService.Annuaire(
                utilisateur.getPublicId(), utilisateur.getNom(), utilisateur.getPrenom(), utilisateur.getRole().name());
    }

}
