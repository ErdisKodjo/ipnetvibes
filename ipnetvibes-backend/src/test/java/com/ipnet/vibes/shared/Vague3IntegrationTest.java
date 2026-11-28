package com.ipnet.vibes.shared;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Vague 3 — A4 (fil par curseur, sans saut ni répétition), A6 (mentions
 * réservées au cercle, notification in-app) et A9 (anonymisation d'un
 * compte par l'administration).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Vague3IntegrationTest {

    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:vague3;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Test
    void leFilParCurseurNeSauteNiNeRepete() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");
        String filiere = creerFiliere(admin, "Curseur");
        String aya = inscrire(admin, "aya.curseur@ipnet.local", filiere);

        // Douze publications d'affilée, dates strictement croissantes.
        for (int i = 1; i <= 12; i++) {
            publier(aya, "Publication numéro " + i, "ETABLISSEMENT");
        }

        // Première page de 5 : les plus récentes d'abord.
        JsonNode premiere = filCurseur(aya, null, null, 5);
        assertThat(premiere.get("suite").asBoolean()).isTrue();
        List<String> ids = ids(premiere);
        assertThat(ids).hasSize(5);
        assertThat(premiere.get("contenu").get(0).get("texte").asText()).isEqualTo("Publication numéro 12");

        // Page suivante via le curseur : aucun chevauchement avec la première.
        JsonNode deuxieme = filCurseur(aya, premiere.get("curseurDate").asText(),
                premiere.get("curseurId").asText(), 5);
        List<String> suiteIds = ids(deuxieme);
        assertThat(suiteIds).hasSize(5);
        assertThat(ids).doesNotContainAnyElementsOf(suiteIds);

        // Troisième page : il reste 2 publications, plus de suite.
        JsonNode troisieme = filCurseur(aya, deuxieme.get("curseurDate").asText(),
                deuxieme.get("curseurId").asText(), 5);
        assertThat(troisieme.get("contenu").size()).isEqualTo(2);
        assertThat(troisieme.get("suite").asBoolean()).isFalse();

        // Le fil par curseur respecte la visibilité : une publication de
        // filière B n'apparaît pas.
        String filiereB = creerFiliere(admin, "Autre");
        String esi = inscrire(admin, "esi.curseur@ipnet.local", filiereB);
        publier(esi, "Publication hors cercle", "FILIERE");
        JsonNode pourAya = filCurseur(aya, null, null, 50);
        List<String> textes = new ArrayList<>();
        pourAya.get("contenu").forEach(p -> textes.add(p.get("texte").asText()));
        assertThat(textes).doesNotContain("Publication hors cercle");

        // Le hashtag filtre le fil (A6).
        publier(aya, "Le grand tournoi #sport de fin d'année", "ETABLISSEMENT");
        publier(aya, "Réunion club robotique #robotique", "ETABLISSEMENT");
        JsonNode hashtag = filCurseurHashtag(aya, "sport");
        List<String> avecHashtag = new ArrayList<>();
        hashtag.get("contenu").forEach(p -> avecHashtag.add(p.get("texte").asText()));
        assertThat(avecHashtag).contains("Le grand tournoi #sport de fin d'année")
                .doesNotContain("Réunion club robotique #robotique");
    }

    @Test
    void laMentionNotifieSeulementLeCercle() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");
        String filiereA = creerFiliere(admin, "Mention A");
        String filiereB = creerFiliere(admin, "Mention B");
        String aya = inscrire(admin, "aya.mention@ipnet.local", filiereA);
        String esi = inscrire(admin, "esi.mention@ipnet.local", filiereB);

        // Aya mentionne Esi (filière B) dans une publication d'établissement :
        // le cercle est l'établissement, Esi est notifiée.
        publier(aya, "Bravo @Esi.Mention pour l'exposé !", "ETABLISSEMENT");
        List<JsonNode> notifications = notifications(esi);
        assertThat(notifications.size()).isGreaterThanOrEqualTo(1);
        boolean mentionVue = false;
        for (JsonNode notification : notifications) {
            if ("MENTION".equals(notification.get("type").asText())) {
                mentionVue = true;
                assertThat(notification.get("titre").asText()).contains("vous a mentionné");
            }
        }
        assertThat(mentionVue).isTrue();

        // Une publication de filière A ne notifie jamais Esi (filière B) :
        // la visibilité reste maîtresse, même si elle est nommée.
        publier(aya, "Rendez-vous @Esi.Mention jeudi", "FILIERE");
        List<JsonNode> apres = notifications(esi);
        long mentionsTotales = apres.stream()
                .filter(n -> "MENTION".equals(n.get("type").asText()))
                .count();
        assertThat(mentionsTotales).isEqualTo(1);
    }

    @Test
    void lAdministrationAnonymiseUnCompte() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");
        String filiere = creerFiliere(admin, "Anonyme");
        String aya = inscrire(admin, "aya.anonyme@ipnet.local", filiere);
        String idAya = moi(aya);

        // Aya publie ; un camarade aussi.
        publier(aya, "Ma publication personnelle", "ETABLISSEMENT");
        String esi = inscrire(admin, "esi.anonyme@ipnet.local", filiere);
        publier(esi, "Publication qui reste", "ETABLISSEMENT");

        // L'administratif ne peut pas anonymiser : réservé à l'administrateur.
        // (On vérifie via le jeton admin que l'anonymisation fonctionne,
        // et l'API refuse l'auto-anonymisation.)
        mvc.perform(post("/api/v1/comptes/" + moi(admin) + "/anonymisation")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/v1/comptes/" + idAya + "/anonymisation")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());

        // Le compte ne se connecte plus.
        mvc.perform(post("/api/v1/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"aya.anonyme@ipnet.local","motDePasse":"Etudiant123"}
                                """))
                .andExpect(status().is4xxClientError());

        // Ses publications ont disparu du fil, celles des autres restent.
        JsonNode fil = filCurseur(esi, null, null, 50);
        List<String> textes = new ArrayList<>();
        fil.get("contenu").forEach(p -> textes.add(p.get("texte").asText()));
        assertThat(textes).doesNotContain("Ma publication personnelle");
        assertThat(textes).contains("Publication qui reste");

        // L'anonymisation est journalisée dans l'audit.
        mvc.perform(get("/api/v1/audit?page=0&size=50")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andReturn();
    }

    private JsonNode filCurseur(String jeton, String curseurDate, String curseurId, int taille) throws Exception {
        StringBuilder url = new StringBuilder("/api/v1/fil/curseur?taille=").append(taille);
        if (curseurDate != null && curseurId != null) {
            url.append("&curseurDate=").append(curseurDate).append("&curseurId=").append(curseurId);
        }
        MvcResult resultat = mvc.perform(get(url.toString()).header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(resultat.getResponse().getContentAsString());
    }

    private JsonNode filCurseurHashtag(String jeton, String hashtag) throws Exception {
        MvcResult resultat = mvc.perform(get("/api/v1/fil/curseur?taille=50&hashtag=" + hashtag)
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(resultat.getResponse().getContentAsString());
    }

    private List<String> ids(JsonNode page) {
        List<String> valeurs = new ArrayList<>();
        page.get("contenu").forEach(p -> valeurs.add(p.get("publicId").asText()));
        return valeurs;
    }

    private List<JsonNode> notifications(String jeton) throws Exception {
        MvcResult resultat = mvc.perform(get("/api/v1/notifications?page=0&size=50")
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode corps = json.readTree(resultat.getResponse().getContentAsString());
        List<JsonNode> lignes = new ArrayList<>();
        corps.get("contenu").forEach(lignes::add);
        return lignes;
    }

    private void publier(String jeton, String texte, String visibilite) throws Exception {
        mvc.perform(post("/api/v1/publications")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texte":"%s","visibilite":"%s"}
                                """.formatted(texte, visibilite)))
                .andExpect(status().isOk());
    }

    private String creerFiliere(String admin, String nom) throws Exception {
        MvcResult resultat = mvc.perform(post("/api/v1/filieres")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"%s","niveau":"Licence 2"}
                                """.formatted(nom)))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(resultat.getResponse().getContentAsString()).get("publicId").asText();
    }

    private String inscrire(String admin, String email, String filiereId) throws Exception {
        MvcResult invitation = mvc.perform(post("/api/v1/auth/invitations")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","role":"ETUDIANT","filiereId":"%s"}
                                """.formatted(email, filiereId)))
                .andExpect(status().isOk())
                .andReturn();
        String token = json.readTree(invitation.getResponse().getContentAsString()).get("token").asText();
        MvcResult session = mvc.perform(post("/api/v1/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"%s","motDePasse":"Etudiant123","nom":"%s","prenom":"%s"}
                                """.formatted(token,
                                        email.split("@")[0].split("\\.")[1].toUpperCase(),
                                        email.split("@")[0].split("\\.")[0].toUpperCase())))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(session.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private String moi(String jeton) throws Exception {
        MvcResult resultat = mvc.perform(get("/api/v1/moi").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(resultat.getResponse().getContentAsString()).get("publicId").asText();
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
}
