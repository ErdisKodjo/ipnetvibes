package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.entity.Visibilite;
import com.ipnet.vibes.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A6 — détection des mentions d'une publication. La visibilité reste
 * maîtresse : une mention ne résout que parmi les membres du cercle de la
 * publication (établissement, filière ou groupe). Mentionner quelqu'un
 * hors cercle ne fait rien — pas de contournement de la visibilité par la
 * syntaxe.
 */
@Service
public class MentionService {

    /** @Prénom.Nom ou @prenom.nom — la forme pointée évite les découpages hasardeux. */
    private static final Pattern MENTION = Pattern.compile("@([A-Za-zÀ-ÿ]+)\\.([A-Za-zÀ-ÿ]+)");

    private final UtilisateurRepository utilisateurs;

    public MentionService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    /**
     * Résout les mentions du texte dans le cercle de la publication.
     *
     * @param texte      contenu de la publication
     * @param visibilite visibilité de la publication (définit le cercle)
     * @param filiereId  filière de la publication (visibilité FILIERE)
     * @param groupeId   groupe de la publication (visibilité GROUPE)
     * @param auteurId   l'auteur, jamais notifié pour sa propre mention
     * @return les membres du cercle mentionnés, sans doublon
     */
    @Transactional(readOnly = true)
    public List<Utilisateur> resoudre(String texte, Visibilite visibilite, UUID filiereId, UUID groupeId, UUID auteurId) {
        Set<String> jetons = jetons(texte);
        if (jetons.isEmpty()) {
            return List.of();
        }
        List<Utilisateur> cercle = cercle(visibilite, filiereId, groupeId);
        Set<UUID> trouves = new LinkedHashSet<>();
        for (Utilisateur membre : cercle) {
            if (membre.getPublicId().equals(auteurId)) {
                continue;
            }
            String cle = cleMention(membre);
            if (jetons.contains(cle)) {
                trouves.add(membre.getPublicId());
            }
        }
        List<Utilisateur> mentionnes = new ArrayList<>();
        for (UUID id : trouves) {
            Optional<Utilisateur> trouve = cercle.stream().filter(u -> u.getPublicId().equals(id)).findFirst();
            trouve.ifPresent(mentionnes::add);
        }
        return mentionnes;
    }

    /** Les jetons @prenom.nom du texte, en minuscules et sans accents. */
    public Set<String> jetons(String texte) {
        Set<String> jetons = new LinkedHashSet<>();
        Matcher matcher = MENTION.matcher(texte == null ? "" : texte);
        while (matcher.find()) {
            jetons.add(normaliser(matcher.group(1)) + "." + normaliser(matcher.group(2)));
        }
        return jetons;
    }

    private List<Utilisateur> cercle(Visibilite visibilite, UUID filiereId, UUID groupeId) {
        if (visibilite == Visibilite.FILIERE && filiereId != null) {
            return utilisateurs.findByFiliere_PublicId(filiereId);
        }
        if (visibilite == Visibilite.GROUPE && groupeId != null) {
            return utilisateurs.findByGroupe_PublicId(groupeId);
        }
        return utilisateurs.findAll();
    }

    private String cleMention(Utilisateur membre) {
        return normaliser(membre.getPrenom()) + "." + normaliser(membre.getNom());
    }

    private String normaliser(String valeur) {
        if (valeur == null) {
            return "";
        }
        String sansAccent = java.text.Normalizer.normalize(valeur, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sansAccent.toLowerCase(Locale.ROOT);
    }
}
