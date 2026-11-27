package com.ipnet.vibes.academic;

import tools.jackson.databind.ObjectMapper;
import com.ipnet.vibes.service.interfaces.Courrier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LmsIntegrationTest {

    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:lms;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    Boite boite;

    @Test
    void parcoursCoursDevoirNoteQuizEtEmploiDuTemps() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");
        String filiereId = id(mvc.perform(post("/api/v1/filieres")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Réseaux","niveau":"Licence 1"}
                        """)).andExpect(status().isOk()).andReturn());

        String enseignant = inscrire(admin, "ama@ipnet.local", "ENSEIGNANT", null);
        String etudiant = inscrire(admin, "aya@ipnet.local", "ETUDIANT", filiereId);
        String etudiantId = json.readTree(mvc.perform(get("/api/v1/moi")
                        .header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("publicId").asText();

        String coursId = id(mvc.perform(post("/api/v1/cours")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Algorithmique","code":"ALGO1","filiereId":"%s","annee":"2026-2027"}
                        """.formatted(filiereId))).andExpect(status().isOk()).andReturn());

        String chapitreId = id(mvc.perform(post("/api/v1/cours/" + coursId + "/chapitres")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"titre":"Introduction","ordre":1}
                        """)).andExpect(status().isOk()).andReturn());

        MockMultipartFile support = new MockMultipartFile("fichier", "intro.txt", "text/plain", "bonjour".getBytes());
        String ressourceId = id(mvc.perform(multipart("/api/v1/chapitres/" + chapitreId + "/ressources")
                .file(support)
                .param("titre", "Support")
                .header("Authorization", "Bearer " + enseignant)).andExpect(status().isOk()).andReturn());

        mvc.perform(post("/api/v1/cours/" + coursId + "/inscriptions")
                        .header("Authorization", "Bearer " + enseignant)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"etudiantId":"%s"}
                                """.formatted(etudiantId)))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/ressources/" + ressourceId).header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andExpect(content().bytes("bonjour".getBytes()));

        String devoirId = creerDevoir(enseignant, coursId, "TP1", Instant.now().plus(2, ChronoUnit.DAYS), true);
        MockMultipartFile copie = new MockMultipartFile("fichier", "tp1.txt", "text/plain", "ma copie".getBytes());
        mvc.perform(multipart("/api/v1/devoirs/" + devoirId + "/rendus")
                        .file(copie)
                        .header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("RENDU"));
        assertThat(boite.corps()).anyMatch(corps -> corps.contains("TP1") && corps.contains("aya@ipnet.local"));

        String ferme = creerDevoir(enseignant, coursId, "TP0", Instant.now().minus(1, ChronoUnit.HOURS), false);
        mvc.perform(multipart("/api/v1/devoirs/" + ferme + "/rendus")
                        .file(copie)
                        .header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("DEPOT_REFUSE"));

        String noteId = id(mvc.perform(post("/api/v1/cours/" + coursId + "/notes")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"etudiantId":"%s","devoirId":"%s","valeur":14,"bareme":20,"appreciation":"Bien"}
                        """.formatted(etudiantId, devoirId))).andExpect(status().isOk()).andReturn());
        mvc.perform(get("/api/v1/cours/" + coursId + "/notes").header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mvc.perform(post("/api/v1/notes/" + noteId + "/publication").header("Authorization", "Bearer " + enseignant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publiee").value(true));
        mvc.perform(get("/api/v1/cours/" + coursId + "/notes").header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].valeur").value(14));
        mvc.perform(get("/api/v1/cours/" + coursId + "/moyenne").header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moyenne").value(14.00));
        mvc.perform(get("/api/v1/devoirs/" + devoirId).header("Authorization", "Bearer " + etudiant))
                .andExpect(jsonPath("$.statut").value("CORRIGE"));
        assertThat(boite.corps()).anyMatch(corps -> corps.contains("Algorithmique"));

        String quizId = id(mvc.perform(post("/api/v1/cours/" + coursId + "/quiz")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "titre":"Contrôle","tentativesMax":2,"dureeMin":15,
                          "questions":[
                            {"type":"QCM","enonce":"2+2","bareme":1,"choix":["3","4"],"bonneReponse":1},
                            {"type":"TROUS","enonce":"Langage","bareme":1,"attendue":"Java"},
                            {"type":"ASSOCIATION","enonce":"Paires","bareme":1,"paires":[{"gauche":"a","droite":"1"},{"gauche":"b","droite":"2"}]},
                            {"type":"COURTE","enonce":"Oui ?","bareme":1,"attendue":"oui"}
                          ]
                        }
                        """)).andExpect(status().isOk()).andReturn());
        mvc.perform(post("/api/v1/quiz/" + quizId + "/tentatives")
                        .header("Authorization", "Bearer " + etudiant)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"reponses":[
                                  {"index":1},
                                  {"texte":"java"},
                                  {"paires":[{"gauche":"b","droite":"2"},{"gauche":"a","droite":"1"}]},
                                  {"texte":"Oui"}
                                ]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(4))
                .andExpect(jsonPath("$.statut").value("CORRIGEE"));

        mvc.perform(post("/api/v1/seances")
                        .header("Authorization", "Bearer " + enseignant)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"filiereId":"%s","coursId":"%s","salle":"B12","jour":"LUNDI","heureDebut":"08:00","heureFin":"10:00"}
                                """.formatted(filiereId, coursId)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/filieres/" + filiereId + "/seances/ical").header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SUMMARY:B12")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("RRULE:FREQ=WEEKLY")));
    }

    private String creerDevoir(String enseignant, String coursId, String titre, Instant limite, boolean retard) throws Exception {
        return id(mvc.perform(post("/api/v1/cours/" + coursId + "/devoirs")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"titre":"%s","consigne":"À rendre","dateLimite":"%s","bareme":20,"autoriseRetard":%s}
                        """.formatted(titre, limite, retard))).andExpect(status().isOk()).andReturn());
    }

    private String inscrire(String admin, String email, String role, String filiereId) throws Exception {
        String corps = filiereId == null
                ? """
                {"email":"%s","role":"%s"}
                """.formatted(email, role)
                : """
                {"email":"%s","role":"%s","filiereId":"%s"}
                """.formatted(email, role, filiereId);
        MvcResult invitation = mvc.perform(post("/api/v1/auth/invitations")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isOk())
                .andReturn();
        String token = json.readTree(invitation.getResponse().getContentAsString()).get("token").asText();
        MvcResult session = mvc.perform(post("/api/v1/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"%s","motDePasse":"Etudiant123","nom":"Test","prenom":"User"}
                                """.formatted(token)))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(session.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private String jeton(String email, String motDePasse) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","motDePasse":"%s"}
                                """.formatted(email, motDePasse)))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private String id(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString()).get("publicId").asText();
    }

    @TestConfiguration
    static class CourrierTest {
        @Bean
        @Primary
        Boite boite() {
            return new Boite();
        }
    }

    static class Boite implements Courrier {
        private final List<String> messages = new ArrayList<>();

        @Override
        public void envoyer(String destinataire, String sujet, String corps) {
            messages.add(corps);
        }

        List<String> corps() {
            return messages;
        }
    }
}
