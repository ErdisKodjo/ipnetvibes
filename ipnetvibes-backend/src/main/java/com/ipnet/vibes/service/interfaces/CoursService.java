package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Chapitre;
import com.ipnet.vibes.entity.Cours;
import com.ipnet.vibes.entity.Ressource;
import java.util.List;
import java.util.UUID;

public interface CoursService {

public record Detail(UUID publicId, String nom, String code, String annee, UUID filiereId, List<ChapitreDetail> chapitres) {
}

public record ChapitreDetail(UUID publicId, String titre, int ordre, List<RessourceDetail> ressources) {
}

public record RessourceDetail(UUID publicId, String titre, String nomFichier) {
}

    Cours creer(String nom, String code, UUID filiereId, String annee);
    List<Cours> visibles();
    List<Cours> deLEtudiant(UUID etudiantId);
    Detail detail(UUID coursId);
    Chapitre ajouterChapitre(UUID coursId, String titre, int ordre);
    Ressource ajouterRessource(UUID chapitreId, String titre, String nomFichier, byte[] contenu);
    Ressource telecharger(UUID ressourceId);
    byte[] contenu(Ressource ressource);
    void inscrire(UUID coursId, UUID etudiantId);
}
