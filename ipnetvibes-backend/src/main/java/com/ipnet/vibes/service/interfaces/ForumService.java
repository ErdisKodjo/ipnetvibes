package com.ipnet.vibes.service.interfaces;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ForumService {

    record QuestionVue(UUID publicId, UUID auteurId, String nom, String prenom, String titre, String texte,
                       Instant creeLe, long reponses) {
    }

    record ReponseVue(UUID publicId, UUID auteurId, String nom, String prenom, String texte, Instant creeLe) {
    }

    QuestionVue poser(UUID coursId, String titre, String texte);

    List<QuestionVue> duCours(UUID coursId);

    List<ReponseVue> reponses(UUID questionId);

    ReponseVue repondre(UUID questionId, String texte);
}
