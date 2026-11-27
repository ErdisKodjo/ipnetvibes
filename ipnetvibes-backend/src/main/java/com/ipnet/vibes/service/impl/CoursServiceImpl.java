package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.CoursService;

import com.ipnet.vibes.entity.Chapitre;
import com.ipnet.vibes.entity.Cours;
import com.ipnet.vibes.entity.InscriptionCours;
import com.ipnet.vibes.entity.Ressource;
import com.ipnet.vibes.repository.ChapitreRepository;
import com.ipnet.vibes.repository.CoursRepository;
import com.ipnet.vibes.repository.InscriptionCoursRepository;
import com.ipnet.vibes.repository.LienParentRepository;
import com.ipnet.vibes.repository.RessourceRepository;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.FiliereRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.service.interfaces.StockageFichiers;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CoursServiceImpl implements CoursService {

    private final CoursRepository cours;
    private final ChapitreRepository chapitres;
    private final RessourceRepository ressources;
    private final InscriptionCoursRepository inscriptions;
    private final LienParentRepository liens;
    private final FiliereRepository filieres;
    private final UtilisateurRepository utilisateurs;
    private final AccesCours acces;
    private final StockageFichiers stockage;

    public CoursServiceImpl(CoursRepository cours, ChapitreRepository chapitres, RessourceRepository ressources,
                        InscriptionCoursRepository inscriptions, LienParentRepository liens, FiliereRepository filieres,
                        UtilisateurRepository utilisateurs, AccesCours acces, StockageFichiers stockage) {
        this.cours = cours;
        this.chapitres = chapitres;
        this.ressources = ressources;
        this.inscriptions = inscriptions;
        this.liens = liens;
        this.filieres = filieres;
        this.utilisateurs = utilisateurs;
        this.acces = acces;
        this.stockage = stockage;
    }

    @Transactional
    public Cours creer(String nom, String code, UUID filiereId, String annee) {
        Utilisateur auteur = acces.courant();
        if (auteur.getRole() != RoleUtilisateur.ENSEIGNANT && auteur.getRole() != RoleUtilisateur.ADMINISTRATEUR) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul un enseignant peut créer un cours");
        }
        if (!filieres.existsByPublicId(filiereId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FILIERE_INCONNUE", "Filière introuvable");
        }
        return cours.save(new Cours(nom.trim(), code.trim(), filiereId, auteur.getPublicId(), annee.trim()));
    }

    @Transactional(readOnly = true)
    public List<Cours> visibles() {
        Utilisateur utilisateur = acces.courant();
        if (utilisateur.getRole() == RoleUtilisateur.ADMINISTRATEUR) {
            return cours.findAll();
        }
        if (utilisateur.getRole() == RoleUtilisateur.ENSEIGNANT) {
            return cours.findByEnseignantId(utilisateur.getPublicId());
        }
        if (utilisateur.getRole() == RoleUtilisateur.PARENT) {
            return liens.findByParentId(utilisateur.getPublicId()).stream()
                    .flatMap(lien -> inscriptions.findByEtudiantId(lien.getEtudiantId()).stream())
                    .map(InscriptionCours::getCoursId)
                    .distinct()
                    .map(acces::lire)
                    .toList();
        }
        return inscriptions.findByEtudiantId(utilisateur.getPublicId()).stream()
                .map(inscription -> acces.lire(inscription.getCoursId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Cours> deLEtudiant(UUID etudiantId) {
        Utilisateur utilisateur = acces.courant();
        if (utilisateur.getRole() != RoleUtilisateur.PARENT || !liens.existsByParentIdAndEtudiantId(utilisateur.getPublicId(), etudiantId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Cet étudiant n'est pas lié à votre compte");
        }
        return inscriptions.findByEtudiantId(etudiantId).stream()
                .map(inscription -> acces.lire(inscription.getCoursId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public CoursService.Detail detail(UUID coursId) {
        Cours trouve = acces.exigerLecture(coursId);
        List<CoursService.ChapitreDetail> contenu = chapitres.findByCoursIdOrderByOrdreAsc(coursId).stream()
                .map(chapitre -> new CoursService.ChapitreDetail(
                        chapitre.getPublicId(),
                        chapitre.getTitre(),
                        chapitre.getOrdre(),
                        ressources.findByChapitreId(chapitre.getPublicId()).stream()
                                .map(ressource -> new CoursService.RessourceDetail(ressource.getPublicId(), ressource.getTitre(), ressource.getNomFichier()))
                                .toList()
                ))
                .toList();
        return new CoursService.Detail(trouve.getPublicId(), trouve.getNom(), trouve.getCode(), trouve.getAnnee(), trouve.getFiliereId(), contenu);
    }

    @Transactional
    public Chapitre ajouterChapitre(UUID coursId, String titre, int ordre) {
        acces.exigerGestion(coursId);
        return chapitres.save(new Chapitre(coursId, titre.trim(), ordre));
    }

    @Transactional
    public Ressource ajouterRessource(UUID chapitreId, String titre, String nomFichier, byte[] contenu) {
        Chapitre chapitre = chapitres.findByPublicId(chapitreId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CHAPITRE_INTROUVABLE", "Chapitre introuvable"));
        acces.exigerGestion(chapitre.getCoursId());
        if (contenu.length == 0 || contenu.length > 20 * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FICHIER_REFUSE", "Le fichier est vide ou dépasse 20 Mo");
        }
        String cle = stockage.deposer("cours/" + chapitre.getCoursId(), nomFichier, contenu);
        return ressources.save(new Ressource(chapitreId, titre.trim(), nomFichier, cle));
    }

    @Transactional(readOnly = true)
    public Ressource telecharger(UUID ressourceId) {
        Ressource ressource = ressources.findByPublicId(ressourceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "RESSOURCE_INTROUVABLE", "Ressource introuvable"));
        Chapitre chapitre = chapitres.findByPublicId(ressource.getChapitreId()).orElseThrow();
        acces.exigerLecture(chapitre.getCoursId());
        return ressource;
    }

    public byte[] contenu(Ressource ressource) {
        return stockage.lire(ressource.getCleStockage());
    }

    @Transactional
    public void inscrire(UUID coursId, UUID etudiantId) {
        acces.exigerGestion(coursId);
        Utilisateur etudiant = utilisateurs.findByPublicId(etudiantId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "ETUDIANT_INCONNU", "Étudiant introuvable"));
        if (etudiant.getRole() != RoleUtilisateur.ETUDIANT) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ROLE_INVALIDE", "Seuls les étudiants sont inscrits à un cours");
        }
        if (!inscriptions.existsByCoursIdAndEtudiantId(coursId, etudiantId)) {
            inscriptions.save(new InscriptionCours(coursId, etudiantId));
        }
    }

}
