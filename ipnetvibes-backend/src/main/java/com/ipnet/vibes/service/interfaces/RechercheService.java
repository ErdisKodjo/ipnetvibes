package com.ipnet.vibes.service.interfaces;

import java.util.List;
import java.util.UUID;

/**
 * A2 — recherche globale du campus. Un seul champ cherche dans les
 * publications du fil, les clubs, les événements publiés et les questions
 * de forum, toujours filtré par les cercles du membre : on ne voit jamais
 * par la recherche ce qu'on ne verrait pas en consultant.
 */
public interface RechercheService {

    ResultatRecherche chercher(String terme, int limite);

    /**
     * Résultats groupés par nature, prêts à afficher.
     *
     * @param publications publications du fil du membre concordant avec le terme
     * @param clubs        clubs ( publics, ou privés dont le membre fait partie)
     * @param evenements   événements publiés à venir concordant avec le terme
     * @param forum        questions de forum des cours du membre concordant avec le terme
     */
    record ResultatRecherche(List<LignePublication> publications,
                             List<LigneClub> clubs,
                             List<LigneEvenement> evenements,
                             List<LigneForum> forum) {

        public boolean vide() {
            return publications.isEmpty() && clubs.isEmpty() && evenements.isEmpty() && forum.isEmpty();
        }
    }

    record LignePublication(UUID publicId, UUID auteurId, String texte, String visibilite) {
    }

    record LigneClub(UUID publicId, String nom, boolean membre) {
    }

    record LigneEvenement(UUID publicId, String titre, String lieu, java.time.Instant debut) {
    }

    record LigneForum(UUID publicId, UUID coursId, String titre, String texte) {
    }
}
