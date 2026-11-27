package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.OptionSondage;
import com.ipnet.vibes.entity.Publication;
import com.ipnet.vibes.entity.Sondage;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.entity.Vote;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.OptionSondageRepository;
import com.ipnet.vibes.repository.SondageRepository;
import com.ipnet.vibes.repository.VoteRepository;
import com.ipnet.vibes.service.interfaces.PublicationService;
import com.ipnet.vibes.service.interfaces.SondageService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
public class SondageServiceImpl implements SondageService {

    private final SondageRepository sondages;
    private final OptionSondageRepository options;
    private final VoteRepository votes;
    private final PublicationService publications;
    private final Acteur acteur;
    private final Clock clock;

    public SondageServiceImpl(SondageRepository sondages, OptionSondageRepository options, VoteRepository votes,
                              PublicationService publications, Acteur acteur, Clock clock) {
        this.sondages = sondages;
        this.options = options;
        this.votes = votes;
        this.publications = publications;
        this.acteur = acteur;
        this.clock = clock;
    }

    @Transactional
    public Vue creer(UUID publicationId, String question, Instant cloture, List<String> libelles) {
        Publication publication = publications.exigerLecture(publicationId);
        Utilisateur auteur = acteur.courant();
        if (!publication.getAuteurId().equals(auteur.getPublicId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul l'auteur ajoute un sondage");
        }
        if (!cloture.isAfter(clock.instant())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CLOTURE_INVALIDE", "La clôture du sondage est dans le futur");
        }
        if (sondages.existsByPublicationId(publicationId)) {
            throw new ApiException(HttpStatus.CONFLICT, "SONDAGE_EXISTANT", "Cette publication a déjà un sondage");
        }
        List<String> propres = libelles.stream().map(String::trim).filter(texte -> !texte.isEmpty()).toList();
        if (propres.size() < 2 || propres.size() > 6) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "OPTIONS_INVALIDES", "Un sondage propose entre 2 et 6 choix");
        }
        if (new HashSet<>(propres).size() != propres.size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "OPTIONS_INVALIDES", "Chaque choix est différent");
        }
        Sondage sondage = sondages.save(new Sondage(publicationId, question.trim(), cloture));
        for (int index = 0; index < propres.size(); index++) {
            options.save(new OptionSondage(sondage.getPublicId(), propres.get(index), index));
        }
        return vue(sondage, auteur.getPublicId());
    }

    @Transactional(readOnly = true)
    public Vue consulter(UUID publicationId) {
        publications.exigerLecture(publicationId);
        return vue(trouver(publicationId), acteur.courant().getPublicId());
    }

    @Transactional
    public Vue voter(UUID publicationId, UUID optionId) {
        publications.exigerLecture(publicationId);
        Sondage sondage = trouver(publicationId);
        if (!clock.instant().isBefore(sondage.getCloture())) {
            throw new ApiException(HttpStatus.CONFLICT, "SONDAGE_CLOS", "Le sondage est clos");
        }
        boolean connue = options.findBySondageIdOrderByOrdreAsc(sondage.getPublicId()).stream()
                .anyMatch(option -> option.getPublicId().equals(optionId));
        if (!connue) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "OPTION_INCONNUE", "Ce choix n'appartient pas au sondage");
        }
        UUID auteurId = acteur.courant().getPublicId();
        Vote vote = votes.findBySondageIdAndAuteurId(sondage.getPublicId(), auteurId)
                .orElseGet(() -> votes.save(new Vote(sondage.getPublicId(), optionId, auteurId)));
        vote.choisir(optionId);
        return vue(sondage, auteurId);
    }

    private Sondage trouver(UUID publicationId) {
        return sondages.findByPublicationId(publicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SONDAGE_ABSENT", "Cette publication n'a pas de sondage"));
    }

    private Vue vue(Sondage sondage, UUID auteurId) {
        UUID choix = votes.findBySondageIdAndAuteurId(sondage.getPublicId(), auteurId)
                .map(Vote::getOptionId)
                .orElse(null);
        List<OptionVue> lignes = options.findBySondageIdOrderByOrdreAsc(sondage.getPublicId()).stream()
                .map(option -> new OptionVue(option.getPublicId(), option.getLibelle(), votes.countByOptionId(option.getPublicId())))
                .toList();
        return new Vue(sondage.getPublicId(), sondage.getQuestion(), sondage.getCloture(),
                clock.instant().isBefore(sondage.getCloture()), choix, lignes);
    }
}
