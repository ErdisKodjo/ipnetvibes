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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ExtensionsIntegrationTest {

    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:extensions;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Test
    void parcoursCompletExtensionsV6aV15EtTableau() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");

        // V6: Etablissement
        mvc.perform(put("/api/v1/etablissement")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"iPNet Institute of Technology","fuseau":"Africa/Lome","annee":"2026-2027"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("iPNet Institute of Technology"))
                .andExpect(jsonPath("$.fuseau").value("Africa/Lome"));

        mvc.perform(get("/api/v1/etablissement").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("iPNet Institute of Technology"));

        // Filière & Utilisateurs
        String filiereId = id(mvc.perform(post("/api/v1/filieres")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Génie Logiciel V6","niveau":"Licence 2"}
                        """)).andExpect(status().isOk()).andReturn());

        String enseignant = inscrire(admin, "prof.ext@ipnet.local", "ENSEIGNANT", null);
        String etudiant = inscrire(admin, "etu.ext@ipnet.local", "ETUDIANT", filiereId);
        String etudiantId = json.readTree(mvc.perform(get("/api/v1/moi")
                        .header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("publicId").asText();

        String parent = inscrire(admin, "parent.ext@ipnet.local", "PARENT", null);
        String parentId = json.readTree(mvc.perform(get("/api/v1/moi")
                        .header("Authorization", "Bearer " + parent))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("publicId").asText();

        // V8: Lien Parent
        mvc.perform(post("/api/v1/liens-parent")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"parentId":"%s","etudiantId":"%s"}
                        """.formatted(parentId, etudiantId)))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/enfants").header("Authorization", "Bearer " + parent))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].publicId").value(etudiantId));

        // Cours & Inscription
        String coursId = id(mvc.perform(post("/api/v1/cours")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Architecture Logicielle","code":"ARCHI","filiereId":"%s","annee":"2026-2027"}
                        """.formatted(filiereId))).andExpect(status().isOk()).andReturn());

        mvc.perform(post("/api/v1/cours/" + coursId + "/inscriptions")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"etudiantId":"%s"}
                        """.formatted(etudiantId)))
                .andExpect(status().isOk());

        // V7: Seance & Absence / Appel
        String seanceId = id(mvc.perform(post("/api/v1/seances")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"coursId":"%s","filiereId":"%s","salle":"Labo 3","jour":"LUNDI","heureDebut":"08:00","heureFin":"10:00"}
                        """.formatted(coursId, filiereId))).andExpect(status().isOk()).andReturn());

        String lundi = LocalDate.now().with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.MONDAY)).toString();
        mvc.perform(get("/api/v1/seances/" + seanceId + "/appel")
                .header("Authorization", "Bearer " + enseignant)
                .param("jour", lundi))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].etudiantId").value(etudiantId));

        mvc.perform(put("/api/v1/seances/" + seanceId + "/appel")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"jour":"%s","lignes":[{"etudiantId":"%s","present":true}]}
                        """.formatted(lundi, etudiantId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].present").value(true));

        // V10: Groupe de travail
        String groupeId = id(mvc.perform(post("/api/v1/cours/" + coursId + "/groupes-travail")
                .header("Authorization", "Bearer " + etudiant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Equipe Alpha"}
                        """)).andExpect(status().isOk()).andReturn());

        mvc.perform(get("/api/v1/cours/" + coursId + "/groupes-travail")
                .header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Equipe Alpha"));

        // V11: Forum academique
        String questionId = id(mvc.perform(post("/api/v1/cours/" + coursId + "/forum")
                .header("Authorization", "Bearer " + etudiant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"titre":"Question Spring Boot 3","texte":"Comment fonctionne la validation ?"}
                        """)).andExpect(status().isOk()).andReturn());

        mvc.perform(post("/api/v1/forum/" + questionId + "/reponses")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"texte":"Avec Jakarta Bean Validation et @Valid."}
                        """)).andExpect(status().isOk());

        mvc.perform(get("/api/v1/forum/" + questionId + "/reponses")
                .header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].texte").value("Avec Jakarta Bean Validation et @Valid."));

        // V12: Story
        mvc.perform(post("/api/v1/stories")
                .header("Authorization", "Bearer " + etudiant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"texte":"En pleine préparation des examens !","expireLe":"%s"}
                        """.formatted(Instant.now().plus(24, ChronoUnit.HOURS).toString())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.texte").value("En pleine préparation des examens !"));

        mvc.perform(get("/api/v1/stories").header("Authorization", "Bearer " + enseignant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].texte").value("En pleine préparation des examens !"));

        // V13: Club
        String clubId = id(mvc.perform(post("/api/v1/clubs")
                .header("Authorization", "Bearer " + etudiant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Club Robotique","prive":false}
                        """)).andExpect(status().isOk()).andReturn());

        mvc.perform(get("/api/v1/clubs").header("Authorization", "Bearer " + enseignant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Club Robotique"));

        mvc.perform(post("/api/v1/clubs/" + clubId + "/adhesions")
                .header("Authorization", "Bearer " + enseignant))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/clubs/" + clubId + "/publications")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"texte":"Bienvenue au club robotique"}
                        """)).andExpect(status().isOk());

        // V9: Sondage sur une publication
        String pubId = id(mvc.perform(post("/api/v1/publications")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"texte":"Question pour la promo","visibilite":"ETABLISSEMENT"}
                        """)).andExpect(status().isOk()).andReturn());

        String sondageId = id(mvc.perform(post("/api/v1/publications/" + pubId + "/sondage")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "question":"Format de TP préféré ?",
                          "cloture":"%s",
                          "options":["Présentiel","Distanciel"]
                        }
                        """.formatted(Instant.now().plus(5, ChronoUnit.DAYS).toString())))
                .andExpect(status().isOk())
                .andReturn());

        MvcResult sondageRes = mvc.perform(get("/api/v1/publications/" + pubId + "/sondage")
                .header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andReturn();

        String optionId = json.readTree(sondageRes.getResponse().getContentAsString())
                .get("options").get(0).get("publicId").asText();

        mvc.perform(post("/api/v1/publications/" + pubId + "/sondage/votes")
                .header("Authorization", "Bearer " + etudiant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"optionId":"%s"}
                        """.formatted(optionId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.options[0].voix").value(1));

        // V14: Bibliothèque
        MockMultipartFile doc = new MockMultipartFile("fichier", "cours-archi.pdf", "application/pdf", "contenu-cours".getBytes());
        String docId = id(mvc.perform(multipart("/api/v1/filieres/" + filiereId + "/bibliotheque")
                .file(doc)
                .param("titre", "Support Architecture")
                .header("Authorization", "Bearer " + enseignant))
                .andExpect(status().isOk())
                .andReturn());

        mvc.perform(get("/api/v1/filieres/" + filiereId + "/bibliotheque")
                .header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titre").value("Support Architecture"));

        // V15: Badges
        String badgeId = id(mvc.perform(post("/api/v1/badges")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Major de promo","description":"Meilleure moyenne semestrielle"}
                        """)).andExpect(status().isOk()).andReturn());

        mvc.perform(post("/api/v1/badges/" + badgeId + "/attributions")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"etudiantId":"%s"}
                        """.formatted(etudiantId)))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/badges/moi").header("Authorization", "Bearer " + etudiant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Major de promo"));

        // Tableau de bord ADM-004
        mvc.perform(get("/api/v1/tableau").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comptes").isNumber())
                .andExpect(jsonPath("$.cours").isNumber())
                .andExpect(jsonPath("$.filieres").isNumber());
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
                                {"token":"%s","motDePasse":"Motdepasse123","nom":"Dupont","prenom":"Jean"}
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
        Courrier boite() {
            return (dest, sujet, corps) -> {};
        }
    }
}
