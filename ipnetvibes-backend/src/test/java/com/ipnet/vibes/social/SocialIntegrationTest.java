package com.ipnet.vibes.social;

import tools.jackson.databind.ObjectMapper;
import com.ipnet.vibes.entity.JourSemaine;
import com.ipnet.vibes.service.interfaces.DigestService;
import com.ipnet.vibes.service.interfaces.RappelService;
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

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SocialIntegrationTest {

    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:social;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    Boite boite;

    @Autowired
    DigestService digest;

    @Autowired
    RappelService rappels;

    @Test
    void filCommentairesEvenementPreferencesEtRappels() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");
        String filiereA = creerFiliere(admin, "Génie logiciel");
        String filiereB = creerFiliere(admin, "Réseaux");
        String groupe = id(mvc.perform(post("/api/v1/groupes")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"GL-A","filiereId":"%s"}
                        """.formatted(filiereA))).andExpect(status().isOk()).andReturn());

        String aya = inscrire(admin, "aya.social@ipnet.local", "ETUDIANT", filiereA, groupe);
        String kodjo = inscrire(admin, "kodjo.social@ipnet.local", "ETUDIANT", filiereA, groupe);
        String esi = inscrire(admin, "esi.social@ipnet.local", "ETUDIANT", filiereB, null);
        String enseignant = inscrire(admin, "mawuena.social@ipnet.local", "ENSEIGNANT", null, null);

        String etablissement = publier(aya, "Annonce campus", "ETABLISSEMENT");
        String filiere = publier(aya, "Annonce filière", "FILIERE");
        String duGroupe = publier(aya, "Annonce groupe", "GROUPE");
        publier(aya, "Note privée", "PRIVE");

        assertThat(textes(kodjo)).contains("Annonce campus", "Annonce filière", "Annonce groupe").doesNotContain("Note privée");
        assertThat(textes(esi)).contains("Annonce campus").doesNotContain("Annonce filière", "Annonce groupe", "Note privée");
        assertThat(textes(aya)).contains("Note privée");

        String commentaire = id(mvc.perform(post("/api/v1/publications/" + etablissement + "/commentaires")
                        .header("Authorization", "Bearer " + kodjo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texte":"Bien vu"}
                                """))
                .andExpect(status().isOk())
                .andReturn());
        String reponse = id(mvc.perform(post("/api/v1/publications/" + etablissement + "/commentaires")
                        .header("Authorization", "Bearer " + aya)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texte":"Merci","parentId":"%s"}
                                """.formatted(commentaire)))
                .andExpect(status().isOk())
                .andReturn());
        mvc.perform(post("/api/v1/publications/" + etablissement + "/commentaires")
                        .header("Authorization", "Bearer " + kodjo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texte":"Trop loin","parentId":"%s"}
                                """.formatted(reponse)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("COMMENTAIRE_NIVEAU"));

        mvc.perform(post("/api/v1/publications/" + filiere + "/reactions")
                        .header("Authorization", "Bearer " + kodjo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"AIME"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("AIME"));

        mvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + aya)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenu[?(@.type == 'COMMENTAIRE')].corps").value(org.hamcrest.Matchers.hasItem("Bien vu")))
                .andExpect(jsonPath("$.contenu[?(@.type == 'REACTION')].corps").value(org.hamcrest.Matchers.hasItem("AIME")));
        assertThat(boite.corps()).anyMatch(corps -> corps.equals("Bien vu"));

        MockMultipartFile image = new MockMultipartFile("fichier", "affiche.txt", "text/plain", "affiche".getBytes());
        mvc.perform(multipart("/api/v1/publications/" + etablissement + "/medias").file(image)
                        .header("Authorization", "Bearer " + aya))
                .andExpect(status().isOk());

        Instant debutFerme = Instant.now().minus(2, ChronoUnit.HOURS);
        String ferme = evenement(aya, "Porte ouverte passée", debutFerme, debutFerme.plus(1, ChronoUnit.HOURS), 5);
        mvc.perform(post("/api/v1/evenements/" + ferme + "/publication").header("Authorization", "Bearer " + aya))
                .andExpect(status().isOk());
        rappels.cloturerEvenementsEchus();
        mvc.perform(get("/api/v1/evenements/" + ferme).header("Authorization", "Bearer " + aya))
                .andExpect(jsonPath("$.statut").value("TERMINE"));

        Instant debut = Instant.now().plus(3, ChronoUnit.DAYS);
        String evenement = evenement(aya, "Hackathon", debut, debut.plus(2, ChronoUnit.HOURS), 1);
        mvc.perform(post("/api/v1/evenements/" + evenement + "/inscriptions").header("Authorization", "Bearer " + kodjo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EVENEMENT_NON_PUBLIE"));
        mvc.perform(post("/api/v1/evenements/" + evenement + "/publication").header("Authorization", "Bearer " + aya))
                .andExpect(jsonPath("$.statut").value("PUBLIE"));
        mvc.perform(post("/api/v1/evenements/" + evenement + "/inscriptions").header("Authorization", "Bearer " + kodjo))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/evenements/" + evenement + "/inscriptions").header("Authorization", "Bearer " + esi))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COMPLET"));

        mvc.perform(put("/api/v1/notifications/preferences")
                        .header("Authorization", "Bearer " + aya)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":true,"push":false,"digest":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.digest").value(true));
        int avant = boite.corps().size();
        mvc.perform(post("/api/v1/publications/" + duGroupe + "/commentaires")
                        .header("Authorization", "Bearer " + kodjo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texte":"digest-secret"}
                                """))
                .andExpect(status().isOk());
        assertThat(boite.corps()).noneMatch(corps -> corps.contains("digest-secret"));
        assertThat(boite.corps()).hasSize(avant);
        digest.envoyer();
        assertThat(boite.corps()).anyMatch(corps -> corps.contains("digest-secret"));

        String cours = id(mvc.perform(post("/api/v1/cours")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Java","code":"JAVA1","filiereId":"%s","annee":"2026-2027"}
                        """.formatted(filiereA))).andExpect(status().isOk()).andReturn());
        String kodjoId = moi(kodjo);
        mvc.perform(post("/api/v1/cours/" + cours + "/inscriptions")
                        .header("Authorization", "Bearer " + enseignant)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"etudiantId":"%s"}
                                """.formatted(kodjoId)))
                .andExpect(status().isOk());
        Instant limite = LocalDate.now(ZoneOffset.UTC).plusDays(1).atTime(12, 0).toInstant(ZoneOffset.UTC);
        mvc.perform(post("/api/v1/cours/" + cours + "/devoirs")
                        .header("Authorization", "Bearer " + enseignant)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"TP Java","consigne":"À rendre","dateLimite":"%s","bareme":20,"autoriseRetard":false}
                                """.formatted(limite)))
                .andExpect(status().isOk());
        rappels.devoirsJourMoinsUn();
        assertThat(types(kodjo)).contains("RAPPEL_DEVOIR");
        assertThat(types(esi)).doesNotContain("RAPPEL_DEVOIR");

        LocalDateTime dansDix = LocalDateTime.now(ZoneOffset.UTC).plusMinutes(10).truncatedTo(ChronoUnit.MINUTES);
        var finSeance = dansDix.toLocalTime().plusMinutes(30);
        if (!finSeance.isAfter(dansDix.toLocalTime())) {
            finSeance = java.time.LocalTime.of(23, 59, 59);
        }
        mvc.perform(post("/api/v1/seances")
                        .header("Authorization", "Bearer " + enseignant)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"filiereId":"%s","coursId":"%s","salle":"A1","jour":"%s","heureDebut":"%s","heureFin":"%s"}
                                """.formatted(filiereA, cours, jour(dansDix.getDayOfWeek()), dansDix.toLocalTime(), finSeance)))
                .andExpect(status().isOk());
        rappels.seancesDansDixMinutes();
        assertThat(types(kodjo)).contains("RAPPEL_SEANCE");
        assertThat(types(esi)).doesNotContain("RAPPEL_SEANCE");

        Instant demain = LocalDate.now(ZoneOffset.UTC).plusDays(1).atTime(15, 0).toInstant(ZoneOffset.UTC);
        String sortie = evenement(aya, "Sortie musée", demain, demain.plus(2, ChronoUnit.HOURS), 10);
        mvc.perform(post("/api/v1/evenements/" + sortie + "/publication").header("Authorization", "Bearer " + aya))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/evenements/" + sortie + "/inscriptions").header("Authorization", "Bearer " + kodjo))
                .andExpect(status().isOk());
        rappels.evenementsJourMoinsUn();
        rappels.evenementsJourMoinsUn();
        assertThat(types(kodjo).stream().filter(type -> type.equals("RAPPEL_EVENEMENT")).count()).isEqualTo(1);
    }

    private List<String> textes(String jeton) throws Exception {
        MvcResult result = mvc.perform(get("/api/v1/fil")
                        .header("Authorization", "Bearer " + jeton)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andReturn();
        List<String> textes = new ArrayList<>();
        json.readTree(result.getResponse().getContentAsString()).get("contenu")
                .forEach(item -> textes.add(item.get("texte").asText()));
        return textes;
    }

    private List<String> types(String jeton) throws Exception {
        MvcResult result = mvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + jeton)
                        .param("page", "0")
                        .param("size", "50"))
                .andExpect(status().isOk())
                .andReturn();
        List<String> types = new ArrayList<>();
        json.readTree(result.getResponse().getContentAsString()).get("contenu")
                .forEach(item -> types.add(item.get("type").asText()));
        return types;
    }

    private String publier(String jeton, String texte, String visibilite) throws Exception {
        return id(mvc.perform(post("/api/v1/publications")
                .header("Authorization", "Bearer " + jeton)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"texte":"%s","visibilite":"%s"}
                        """.formatted(texte, visibilite))).andExpect(status().isOk()).andReturn());
    }

    private String evenement(String jeton, String titre, Instant debut, Instant fin, int capacite) throws Exception {
        return id(mvc.perform(post("/api/v1/evenements")
                .header("Authorization", "Bearer " + jeton)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"titre":"%s","description":"Campus","lieu":"Hall","debut":"%s","fin":"%s","capacite":%d}
                        """.formatted(titre, debut, fin, capacite))).andExpect(status().isOk()).andReturn());
    }

    private String creerFiliere(String admin, String nom) throws Exception {
        return id(mvc.perform(post("/api/v1/filieres")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"%s","niveau":"Licence 2"}
                        """.formatted(nom))).andExpect(status().isOk()).andReturn());
    }

    private String inscrire(String admin, String email, String role, String filiereId, String groupeId) throws Exception {
        String corps = """
                {"email":"%s","role":"%s"%s%s}
                """.formatted(
                email,
                role,
                filiereId == null ? "" : ",\"filiereId\":\"" + filiereId + "\"",
                groupeId == null ? "" : ",\"groupeId\":\"" + groupeId + "\"");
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

    private String moi(String jeton) throws Exception {
        return json.readTree(mvc.perform(get("/api/v1/moi").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("publicId").asText();
    }

    private String id(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString()).get("publicId").asText();
    }

    private String jour(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> JourSemaine.LUNDI.name();
            case TUESDAY -> JourSemaine.MARDI.name();
            case WEDNESDAY -> JourSemaine.MERCREDI.name();
            case THURSDAY -> JourSemaine.JEUDI.name();
            case FRIDAY -> JourSemaine.VENDREDI.name();
            case SATURDAY -> JourSemaine.SAMEDI.name();
            case SUNDAY -> JourSemaine.DIMANCHE.name();
        };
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
        public synchronized void envoyer(String destinataire, String sujet, String corps) {
            messages.add(corps);
        }

        synchronized List<String> corps() {
            return List.copyOf(messages);
        }
    }
}
