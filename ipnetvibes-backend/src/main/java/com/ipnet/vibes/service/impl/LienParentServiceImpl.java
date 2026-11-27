package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.LienParent;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.StatutCompte;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.LienParentRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.LienParentService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class LienParentServiceImpl implements LienParentService {

    private final LienParentRepository liens;
    private final UtilisateurRepository utilisateurs;
    private final AccesCours acces;

    public LienParentServiceImpl(LienParentRepository liens, UtilisateurRepository utilisateurs, AccesCours acces) {
        this.liens = liens;
        this.utilisateurs = utilisateurs;
        this.acces = acces;
    }

    @Transactional
    public void lier(UUID parentId, UUID etudiantId) {
        Utilisateur acteur = acces.courant();
        if (acteur.getRole() != RoleUtilisateur.ADMINISTRATEUR && acteur.getRole() != RoleUtilisateur.ADMINISTRATIF) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul l'administration lie un parent à un étudiant");
        }
        Utilisateur parent = trouver(parentId);
        Utilisateur etudiant = trouver(etudiantId);
        if (parent.getRole() != RoleUtilisateur.PARENT || etudiant.getRole() != RoleUtilisateur.ETUDIANT) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ROLE_LIEN", "Le lien relie un compte parent à un compte étudiant");
        }
        if (parent.getStatut() != StatutCompte.ACTIF || etudiant.getStatut() != StatutCompte.ACTIF) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "COMPTE_INACTIF", "Un compte suspendu ne peut pas être lié");
        }
        if (liens.existsByParentIdAndEtudiantId(parentId, etudiantId)) {
            throw new ApiException(HttpStatus.CONFLICT, "LIEN_EXISTANT", "Ce parent est déjà lié à cet étudiant");
        }
        liens.save(new LienParent(parentId, etudiantId));
    }

    @Transactional(readOnly = true)
    public List<Utilisateur> enfants() {
        Utilisateur acteur = acces.courant();
        if (acteur.getRole() != RoleUtilisateur.PARENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "La liste des étudiants est réservée au parent");
        }
        return liens.findByParentId(acteur.getPublicId()).stream()
                .map(lien -> trouver(lien.getEtudiantId()))
                .sorted(Comparator.comparing(Utilisateur::getNom).thenComparing(Utilisateur::getPrenom))
                .toList();
    }

    public boolean lie(UUID parentId, UUID etudiantId) {
        return liens.existsByParentIdAndEtudiantId(parentId, etudiantId);
    }

    private Utilisateur trouver(UUID id) {
        return utilisateurs.findByPublicId(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PERSONNE_INTROUVABLE", "Compte introuvable"));
    }
}
