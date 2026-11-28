package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Evenement;
import com.ipnet.vibes.entity.QuestionForum;
import com.ipnet.vibes.entity.StatutEvenement;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.entity.Visibilite;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.ClubRepository;
import com.ipnet.vibes.repository.CoursRepository;
import com.ipnet.vibes.repository.EvenementRepository;
import com.ipnet.vibes.repository.InscriptionCoursRepository;
import com.ipnet.vibes.repository.MembreClubRepository;
import com.ipnet.vibes.repository.PublicationRepository;
import com.ipnet.vibes.repository.QuestionForumRepository;
import com.ipnet.vibes.service.interfaces.RechercheService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * A2 — recherche globale : concordance (ILIKE) sur les publications du fil,
 * les clubs, les événements publiés à venir et les questions de forum des
 * cours du membre. La visibilité est respectée partout : les publications
 * restent dans les cercles, les clubs privés n'apparaissent qu'à leurs
 * membres, et le forum ne cherche que dans les cours suivis ou enseignés.
 * L'index tsvector viendra si le volume l'exige ; la concordance suffit
 * largement pour un campus.
 */
@Service
public class RechercheServiceImpl implements RechercheService {

    private static final int LIMITE_PAR_NATURE = 5;
    /** Les événements passés n'intéressent personne dans une recherche. */
    private static final UUID NIL = new UUID(0, 0);

    private final PublicationRepository publications;
    private final ClubRepository clubs;
    private final MembreClubRepository membresClub;
    private final EvenementRepository evenements;
    private final QuestionForumRepository questions;
    private final InscriptionCoursRepository inscriptions;
    private final CoursRepository cours;
    private final Acteur acteur;
    private final Clock clock;

    public RechercheServiceImpl(PublicationRepository publications, ClubRepository clubs,
                                MembreClubRepository membresClub, EvenementRepository evenements,
                                QuestionForumRepository questions, InscriptionCoursRepository inscriptions,
                                CoursRepository cours, Acteur acteur, Clock clock) {
        this.publications = publications;
        this.clubs = clubs;
        this.membresClub = membresClub;
        this.evenements = evenements;
        this.questions = questions;
        this.inscriptions = inscriptions;
        this.cours = cours;
        this.acteur = acteur;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public ResultatRecherche chercher(String terme, int limite) {
        String nettoyé = terme == null ? "" : terme.trim();
        if (nettoyé.length() < 2) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "RECHERCHE_COURTE",
                    "La recherche demande au moins deux caractères");
        }
        int borne = Math.min(Math.max(limite, 1), LIMITE_PAR_NATURE);
        Utilisateur membre = acteur.courant();
        UUID moi = membre.getPublicId();
        UUID filiere = Acteur.filiere(membre) == null ? NIL : Acteur.filiere(membre);
        UUID groupe = Acteur.groupe(membre) == null ? NIL : Acteur.groupe(membre);

        List<LignePublication> publicationsTrouvées = publications.rechercher(
                        nettoyé, moi, filiere, groupe,
                        Visibilite.ETABLISSEMENT, Visibilite.FILIERE, Visibilite.GROUPE,
                        PageRequest.of(0, borne)).stream()
                .map(p -> new LignePublication(p.getPublicId(), p.getAuteurId(), p.getContenu(),
                        p.getVisibilite().name()))
                .toList();

        // Clubs : filtrage mémoire des privés (même règle que la liste des clubs).
        Set<UUID> mesClubs = membresClub.findByUtilisateurId(moi).stream()
                .map(m -> m.getClubId()).collect(Collectors.toSet());
        String needle = nettoyé.toLowerCase();
        List<LigneClub> clubsTrouvés = clubs.findAllByOrderByNomAsc().stream()
                .filter(club -> (!club.isPrive() || mesClubs.contains(club.getPublicId())))
                .filter(club -> club.getNom().toLowerCase().contains(needle))
                .limit(borne)
                .map(club -> new LigneClub(club.getPublicId(), club.getNom(),
                        mesClubs.contains(club.getPublicId())))
                .toList();

        Instant maintenant = clock.instant();
        List<LigneEvenement> evenementsTrouvés = evenements
                .findByStatutOrderByDebutAsc(StatutEvenement.PUBLIE).stream()
                .filter(e -> e.getFin().isAfter(maintenant))
                .filter(e -> e.getTitre().toLowerCase().contains(needle)
                        || e.getDescription().toLowerCase().contains(needle))
                .limit(borne)
                .map(e -> new LigneEvenement(e.getPublicId(), e.getTitre(), e.getLieu(), e.getDebut()))
                .toList();

        // Forum : uniquement les cours que le membre suit ou enseigne.
        Set<UUID> mesCours = inscriptions.findByEtudiantId(moi).stream()
                .map(i -> i.getCoursId()).collect(Collectors.toSet());
        cours.findByEnseignantId(moi).forEach(c -> mesCours.add(c.getPublicId()));
        List<LigneForum> forumTrouvé = questions.rechercher(nettoyé).stream()
                .filter(q -> mesCours.contains(q.getCoursId()))
                .limit(borne)
                .map(q -> new LigneForum(q.getPublicId(), q.getCoursId(), q.getTitre(), q.getTexte()))
                .toList();

        return new ResultatRecherche(publicationsTrouvées, clubsTrouvés, evenementsTrouvés, forumTrouvé);
    }
}
