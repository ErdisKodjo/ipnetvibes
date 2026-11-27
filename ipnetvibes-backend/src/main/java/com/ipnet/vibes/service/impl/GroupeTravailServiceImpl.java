package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Cours;
import com.ipnet.vibes.entity.GroupeTravail;
import com.ipnet.vibes.entity.MembreGroupeTravail;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.GroupeTravailRepository;
import com.ipnet.vibes.repository.InscriptionCoursRepository;
import com.ipnet.vibes.repository.MembreGroupeTravailRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.GroupeTravailService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class GroupeTravailServiceImpl implements GroupeTravailService {

    private final GroupeTravailRepository groupes;
    private final MembreGroupeTravailRepository membres;
    private final InscriptionCoursRepository inscriptions;
    private final UtilisateurRepository utilisateurs;
    private final AccesCours acces;

    public GroupeTravailServiceImpl(GroupeTravailRepository groupes, MembreGroupeTravailRepository membres,
                                    InscriptionCoursRepository inscriptions, UtilisateurRepository utilisateurs,
                                    AccesCours acces) {
        this.groupes = groupes;
        this.membres = membres;
        this.inscriptions = inscriptions;
        this.utilisateurs = utilisateurs;
        this.acces = acces;
    }

    @Transactional
    public Vue creer(UUID coursId, String nom) {
        Cours cours = acces.exigerLecture(coursId);
        Utilisateur acteur = acces.courant();
        if (acteur.getRole() != RoleUtilisateur.ETUDIANT && !acces.peutGerer(acteur, cours)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul un étudiant inscrit ou l'enseignant crée un groupe");
        }
        String titre = nom.trim();
        if (groupes.existsByCoursIdAndNomIgnoreCase(coursId, titre)) {
            throw new ApiException(HttpStatus.CONFLICT, "GROUPE_EXISTANT", "Ce cours a déjà un groupe de ce nom");
        }
        GroupeTravail groupe = groupes.save(new GroupeTravail(coursId, titre));
        if (acteur.getRole() == RoleUtilisateur.ETUDIANT) {
            membres.save(new MembreGroupeTravail(groupe.getPublicId(), acteur.getPublicId()));
        }
        return vue(groupe);
    }

    @Transactional(readOnly = true)
    public List<Vue> duCours(UUID coursId) {
        acces.exigerLecture(coursId);
        return groupes.findByCoursIdOrderByNomAsc(coursId).stream().map(this::vue).toList();
    }

    @Transactional
    public Vue ajouter(UUID groupeId, UUID etudiantId) {
        GroupeTravail groupe = trouver(groupeId);
        Cours cours = acces.lire(groupe.getCoursId());
        Utilisateur acteur = acces.courant();
        if (!acces.peutGerer(acteur, cours) && !membres.existsByGroupeIdAndUtilisateurId(groupeId, acteur.getPublicId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul un membre ou l'enseignant ajoute un étudiant");
        }
        exigerInscrit(cours.getPublicId(), etudiantId);
        if (membres.existsByGroupeIdAndUtilisateurId(groupeId, etudiantId)) {
            throw new ApiException(HttpStatus.CONFLICT, "MEMBRE_EXISTANT", "Cet étudiant est déjà dans le groupe");
        }
        membres.save(new MembreGroupeTravail(groupeId, etudiantId));
        return vue(groupe);
    }

    @Transactional
    public Vue retirer(UUID groupeId, UUID etudiantId) {
        GroupeTravail groupe = trouver(groupeId);
        Cours cours = acces.lire(groupe.getCoursId());
        Utilisateur acteur = acces.courant();
        if (!acces.peutGerer(acteur, cours) && !acteur.getPublicId().equals(etudiantId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Le retrait d'un autre membre est réservé à l'enseignant");
        }
        MembreGroupeTravail membre = membres.findByGroupeIdAndUtilisateurId(groupeId, etudiantId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBRE_INTROUVABLE", "Cet étudiant n'est pas dans le groupe"));
        membres.delete(membre);
        return vue(groupe);
    }

    private void exigerInscrit(UUID coursId, UUID etudiantId) {
        Utilisateur etudiant = utilisateurs.findByPublicId(etudiantId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "ETUDIANT_INCONNU", "Étudiant introuvable"));
        if (etudiant.getRole() != RoleUtilisateur.ETUDIANT || !inscriptions.existsByCoursIdAndEtudiantId(coursId, etudiantId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ETUDIANT_HORS_COURS", "Cet étudiant n'est pas inscrit au cours");
        }
    }

    private GroupeTravail trouver(UUID groupeId) {
        return groupes.findByPublicId(groupeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "GROUPE_INTROUVABLE", "Groupe de travail introuvable"));
    }

    private Vue vue(GroupeTravail groupe) {
        List<Membre> lignes = membres.findByGroupeId(groupe.getPublicId()).stream()
                .map(membre -> utilisateurs.findByPublicId(membre.getUtilisateurId()).orElse(null))
                .filter(utilisateur -> utilisateur != null)
                .sorted(Comparator.comparing(Utilisateur::getNom).thenComparing(Utilisateur::getPrenom))
                .map(utilisateur -> new Membre(utilisateur.getPublicId(), utilisateur.getNom(), utilisateur.getPrenom()))
                .toList();
        return new Vue(groupe.getPublicId(), groupe.getNom(), lignes);
    }
}
