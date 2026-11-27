package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.Cours;
import com.ipnet.vibes.entity.QuestionForum;
import com.ipnet.vibes.entity.ReponseForum;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.repository.QuestionForumRepository;
import com.ipnet.vibes.repository.ReponseForumRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.ForumService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class ForumServiceImpl implements ForumService {

    private final QuestionForumRepository questions;
    private final ReponseForumRepository reponses;
    private final UtilisateurRepository utilisateurs;
    private final AccesCours acces;
    private final Clock clock;

    public ForumServiceImpl(QuestionForumRepository questions, ReponseForumRepository reponses,
                            UtilisateurRepository utilisateurs, AccesCours acces, Clock clock) {
        this.questions = questions;
        this.reponses = reponses;
        this.utilisateurs = utilisateurs;
        this.acces = acces;
        this.clock = clock;
    }

    @Transactional
    public QuestionVue poser(UUID coursId, String titre, String texte) {
        Cours cours = acces.exigerLecture(coursId);
        Utilisateur auteur = auteurAutorise(cours);
        QuestionForum question = questions.save(new QuestionForum(
                coursId, auteur.getPublicId(), titre.trim(), texte.trim(), clock.instant()));
        return vue(question);
    }

    @Transactional(readOnly = true)
    public List<QuestionVue> duCours(UUID coursId) {
        acces.exigerLecture(coursId);
        return questions.findByCoursIdOrderByCreeLeDesc(coursId).stream().map(this::vue).toList();
    }

    @Transactional(readOnly = true)
    public List<ReponseVue> reponses(UUID questionId) {
        QuestionForum question = trouver(questionId);
        acces.exigerLecture(question.getCoursId());
        return reponses.findByQuestionIdOrderByCreeLeAsc(questionId).stream().map(this::vue).toList();
    }

    @Transactional
    public ReponseVue repondre(UUID questionId, String texte) {
        QuestionForum question = trouver(questionId);
        Cours cours = acces.exigerLecture(question.getCoursId());
        Utilisateur auteur = auteurAutorise(cours);
        ReponseForum reponse = reponses.save(new ReponseForum(questionId, auteur.getPublicId(), texte.trim(), clock.instant()));
        return vue(reponse);
    }

    private Utilisateur auteurAutorise(Cours cours) {
        Utilisateur auteur = acces.courant();
        if (auteur.getRole() == RoleUtilisateur.ETUDIANT || acces.peutGerer(auteur, cours)) {
            return auteur;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Le forum s'écrit par les étudiants du cours et l'enseignant");
    }

    private QuestionForum trouver(UUID questionId) {
        return questions.findByPublicId(questionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "QUESTION_INTROUVABLE", "Question introuvable"));
    }

    private QuestionVue vue(QuestionForum question) {
        Utilisateur auteur = utilisateurs.findByPublicId(question.getAuteurId()).orElseThrow();
        return new QuestionVue(question.getPublicId(), auteur.getPublicId(), auteur.getNom(), auteur.getPrenom(),
                question.getTitre(), question.getTexte(), question.getCreeLe(), reponses.countByQuestionId(question.getPublicId()));
    }

    private ReponseVue vue(ReponseForum reponse) {
        Utilisateur auteur = utilisateurs.findByPublicId(reponse.getAuteurId()).orElseThrow();
        return new ReponseVue(reponse.getPublicId(), auteur.getPublicId(), auteur.getNom(), auteur.getPrenom(),
                reponse.getTexte(), reponse.getCreeLe());
    }
}
