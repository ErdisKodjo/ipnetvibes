package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.DocumentBibliotheque;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.DocumentBibliothequeRepository;
import com.ipnet.vibes.repository.FiliereRepository;
import com.ipnet.vibes.repository.LienParentRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.BibliothequeService;
import com.ipnet.vibes.service.interfaces.StockageFichiers;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BibliothequeServiceImpl implements BibliothequeService {

    private final DocumentBibliothequeRepository documents;
    private final FiliereRepository filieres;
    private final LienParentRepository liens;
    private final UtilisateurRepository utilisateurs;
    private final StockageFichiers stockage;
    private final AccesCours acces;

    public BibliothequeServiceImpl(DocumentBibliothequeRepository documents, FiliereRepository filieres,
                                   LienParentRepository liens, UtilisateurRepository utilisateurs,
                                   StockageFichiers stockage, AccesCours acces) {
        this.documents = documents;
        this.filieres = filieres;
        this.liens = liens;
        this.utilisateurs = utilisateurs;
        this.stockage = stockage;
        this.acces = acces;
    }

    @Transactional
    public DocumentBibliotheque deposer(UUID filiereId, String titre, String nomFichier, byte[] contenu) {
        Utilisateur auteur = acces.courant();
        if (auteur.getRole() != RoleUtilisateur.ENSEIGNANT
                && auteur.getRole() != RoleUtilisateur.ADMINISTRATIF
                && auteur.getRole() != RoleUtilisateur.ADMINISTRATEUR) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Le dépôt est réservé à l'équipe enseignante et à l'administration");
        }
        if (titre == null || titre.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "TITRE_REQUIS", "Le document porte un titre");
        }
        exigerFiliere(filiereId);
        if (contenu.length == 0 || contenu.length > 20 * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FICHIER_REFUSE", "Le fichier est vide ou dépasse 20 Mo");
        }
        String nom = nomFichier == null || nomFichier.isBlank() ? "document" : nomFichier;
        String cle = stockage.deposer("bibliotheque/" + filiereId, nom, contenu);
        return documents.save(new DocumentBibliotheque(filiereId, auteur.getPublicId(), titre.trim(), nom, cle));
    }

    @Transactional(readOnly = true)
    public List<DocumentBibliotheque> deLaFiliere(UUID filiereId) {
        exigerLecture(filiereId);
        return documents.findByFiliereIdOrderByTitreAsc(filiereId);
    }

    @Transactional(readOnly = true)
    public DocumentBibliotheque trouver(UUID documentId) {
        DocumentBibliotheque document = documents.findByPublicId(documentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DOCUMENT_INTROUVABLE", "Document introuvable"));
        exigerLecture(document.getFiliereId());
        return document;
    }

    public byte[] contenu(DocumentBibliotheque document) {
        return stockage.lire(document.getCleStockage());
    }

    private void exigerFiliere(UUID filiereId) {
        if (!filieres.existsByPublicId(filiereId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FILIERE_INCONNUE", "Filière introuvable");
        }
    }

    private void exigerLecture(UUID filiereId) {
        exigerFiliere(filiereId);
        Utilisateur lecteur = acces.courant();
        if (lecteur.getRole() == RoleUtilisateur.ENSEIGNANT
                || lecteur.getRole() == RoleUtilisateur.ADMINISTRATIF
                || lecteur.getRole() == RoleUtilisateur.ADMINISTRATEUR) {
            return;
        }
        if (lecteur.getRole() == RoleUtilisateur.ETUDIANT
                && lecteur.getFiliere() != null
                && filiereId.equals(lecteur.getFiliere().getPublicId())) {
            return;
        }
        if (lecteur.getRole() == RoleUtilisateur.PARENT && enfantDeLaFiliere(lecteur.getPublicId(), filiereId)) {
            return;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Cette bibliothèque appartient à une autre filière");
    }

    private boolean enfantDeLaFiliere(UUID parentId, UUID filiereId) {
        return liens.findByParentId(parentId).stream()
                .map(lien -> utilisateurs.findByPublicId(lien.getEtudiantId()).orElse(null))
                .anyMatch(etudiant -> etudiant != null && etudiant.getFiliere() != null
                        && filiereId.equals(etudiant.getFiliere().getPublicId()));
    }
}
