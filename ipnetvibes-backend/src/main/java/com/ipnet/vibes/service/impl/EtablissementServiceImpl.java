package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Etablissement;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.EtablissementRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.EtablissementService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.UUID;

@Service
public class EtablissementServiceImpl implements EtablissementService {

    private final EtablissementRepository etablissements;
    private final UtilisateurRepository utilisateurs;

    public EtablissementServiceImpl(EtablissementRepository etablissements, UtilisateurRepository utilisateurs) {
        this.etablissements = etablissements;
        this.utilisateurs = utilisateurs;
    }

    @Transactional
    public Etablissement courant() {
        return etablissements.findFirstByOrderByIdAsc()
                .orElseGet(() -> etablissements.save(new Etablissement("IPNET", "Europe/Paris", "2026-2027")));
    }

    @Transactional
    public Etablissement enregistrer(String nom, String fuseau, String annee) {
        Utilisateur acteur = acteur();
        if (acteur.getRole() != RoleUtilisateur.ADMINISTRATEUR && acteur.getRole() != RoleUtilisateur.ADMINISTRATIF) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul l'administration modifie l'établissement");
        }
        String zone = fuseau.trim();
        try {
            ZoneId.of(zone);
        } catch (DateTimeException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FUSEAU_INVALIDE", "Fuseau horaire inconnu, par exemple Europe/Paris");
        }
        Etablissement etablissement = courant();
        etablissement.remplacer(nom.trim(), zone, annee.trim());
        return etablissement;
    }

    private Utilisateur acteur() {
        String subject = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurs.findByPublicId(UUID.fromString(subject))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALIDE", "Session expirée ou révoquée"));
    }
}
