package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.InvitationService;

import com.ipnet.vibes.service.interfaces.ImportComptesService;

import com.ipnet.vibes.entity.Filiere;
import com.ipnet.vibes.entity.Groupe;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.repository.FiliereRepository;
import com.ipnet.vibes.repository.GroupeRepository;
import com.ipnet.vibes.service.interfaces.PisteAudit;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ImportComptesServiceImpl implements ImportComptesService {

    private final InvitationService invitations;
    private final FiliereRepository filieres;
    private final GroupeRepository groupes;
    private final PisteAudit audit;

    public ImportComptesServiceImpl(InvitationService invitations, FiliereRepository filieres, GroupeRepository groupes, PisteAudit audit) {
        this.invitations = invitations;
        this.filieres = filieres;
        this.groupes = groupes;
        this.audit = audit;
    }

    public ImportComptesService.Rapport importer(String contenu) {
        if (contenu == null || contenu.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CSV_VIDE", "Le fichier est vide");
        }
        String[] lignes = contenu.split("\\R");
        List<ImportComptesService.Ligne> rapport = new ArrayList<>();
        int reussites = 0;
        boolean enteteVu = false;
        for (int i = 0; i < lignes.length; i++) {
            String brute = lignes[i].trim();
            if (brute.isEmpty()) {
                continue;
            }
            if (!enteteVu) {
                if (!brute.toLowerCase(Locale.ROOT).contains("email")) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "CSV_ENTETE", "La première ligne doit nommer les colonnes, en commençant par email");
                }
                enteteVu = true;
                continue;
            }
            ImportComptesService.Ligne ligne = inviterLigne(i + 1, brute);
            rapport.add(ligne);
            if ("OK".equals(ligne.statut())) {
                reussites++;
            }
        }
        audit.noter(acteur(), "IMPORT_CSV", "INVITATION", reussites + "/" + rapport.size());
        return new ImportComptesService.Rapport(rapport, reussites, rapport.size() - reussites);
    }

    private ImportComptesService.Ligne inviterLigne(int numero, String brute) {
        String separateur = brute.contains(";") ? ";" : ",";
        String[] colonnes = brute.split(separateur, -1);
        if (colonnes.length < 4) {
            return new ImportComptesService.Ligne(numero, "", "ERREUR", "Colonnes attendues : email, nom, prenom, role, filiere, groupe");
        }
        String email = colonnes[0].trim();
        String nom = colonnes[1].trim();
        String prenom = colonnes[2].trim();
        try {
            if (nom.isBlank() || prenom.isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "IDENTITE_INCOMPLETE", "Le nom et le prénom sont requis");
            }
            RoleUtilisateur role = RoleUtilisateur.valueOf(colonnes[3].trim().toUpperCase(Locale.ROOT));
            UUID filiereId = null;
            UUID groupeId = null;
            if (colonnes.length > 4 && !colonnes[4].isBlank()) {
                Filiere filiere = filieres.findFirstByNomIgnoreCase(colonnes[4].trim())
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "FILIERE_INCONNUE", "Filière introuvable"));
                filiereId = filiere.getPublicId();
            }
            if (colonnes.length > 5 && !colonnes[5].isBlank()) {
                if (filiereId == null) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "FILIERE_REQUISE", "Le groupe exige une filière");
                }
                Groupe groupe = groupes.findFirstByNomIgnoreCaseAndFiliere_PublicId(colonnes[5].trim(), filiereId)
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "GROUPE_INCONNU", "Groupe introuvable"));
                groupeId = groupe.getPublicId();
            }
            invitations.inviter(email, role, filiereId, groupeId);
            return new ImportComptesService.Ligne(numero, email, "OK", "Invitation envoyée à " + prenom + " " + nom);
        } catch (IllegalArgumentException exception) {
            return new ImportComptesService.Ligne(numero, email, "ERREUR", "Rôle inconnu");
        } catch (ApiException exception) {
            return new ImportComptesService.Ligne(numero, email, "ERREUR", exception.getMessage());
        }
    }

    private UUID acteur() {
        String nom = SecurityContextHolder.getContext().getAuthentication().getName();
        return UUID.fromString(nom);
    }

}
