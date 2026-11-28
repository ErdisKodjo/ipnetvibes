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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A2 — recherche globale : les publications hors des cercles du membre
 * n'apparaissent jamais, les clubs privés restent invisibles aux
 * non-membres, et le forum ne cherche que dans les cours suivis.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RechercheIntegrationTest {

    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:recherche;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Test
    void laRechercheRespecteLesCerclesDuMembre() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");
        String filiereA = creerFiliere(admin, "Génie logiciel");
        String filiereB = creerFiliere(admin, "Réseaux");

        String aya = inscrire(admin, "aya.recherche@ipnet.local", filiereA);
        String esi = inscrire(admin, "esi.recherche@ipnet.local", filiereB);

        // Publications : une d'établissement, une de la filière B (invisible pour aya).
        publier(aya, "Exposé sur les réseaux de neurones", "ETABLISSEMENT");
        publier(esi, "Exposé interne filière réseaux", "FILIERE");

        // Club public et club privé : aya n'est membre d'aucun.
        String clubPublic = creerClub(admin, "Club robotique", false);
        creerClub(admin, "Club restreint prépa", true);

        // Événement publié à venir portant le terme.
        String evenement = id(mvc.perform(post("/api/v1/evenements")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"Conférence réseaux","description":"Invocation",
                                 "lieu":"Amphi","debut":"%s","fin":"%s","capacite":50}
                                """.formatted(dans(2), dans(4))))
                .andExpect(status().isOk())
                .andReturn());
        mvc.perform(post("/api/v1/evenements/" + evenement + "/publication")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());

        // Un cours de la filière A ; aya s'y inscrit et pose une question de forum.
        String cours = id(mvc.perform(post("/api/v1/cours")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Systèmes","code":"SYS","filiereId":"%s","annee":"2026-2027"}
                                """.formatted(filiereA)))
                .andExpect(status().isOk())
                .andReturn());
        String ayaId = moi(aya);
        mvc.perform(post("/api/v1/cours/" + cours + "/inscriptions")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"etudiantId":"%s"}
                                """.formatted(ayaId)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/cours/" + cours + "/forum")
                        .header("Authorization", "Bearer " + aya)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"Routage exposé","texte":"Comment préparer l'exposé ?"}
                                """))
                .andExpect(status().isOk());

        // Aya (filière A) cherche « exposé » : elle voit sa publication, pas
        // celle de la filière B ; la question de forum de son cours.
        JsonNode resultat = chercher(aya, "exposé");
        List<String> textes = textes(resultat.get("publications"));
        assertThat(textes).contains("Exposé sur les réseaux de neurones")
                .doesNotContain("Exposé interne filière réseaux");

        List<String> forum = noms(resultat.get("forum"));
        assertThat(forum).contains("Routage exposé");

        // Elle cherche « club » : le club public apparaît, pas le privé.
        JsonNode clubs = chercher(aya, "club");
        List<String> nomsClubs = noms(clubs.get("clubs"));
        assertThat(nomsClubs).contains("Club robotique").doesNotContain("Club restreint prépa");

        // Elle cherche « conférence » : l'événement publié à venir apparaît.
        JsonNode evenements = chercher(aya, "conférence");
        List<String> titres = noms(evenements.get("evenements"));
        assertThat(titres).contains("Conférence réseaux");

        // Un terme trop court est refusé.
        mvc.perform(get("/api/v1/recherche?q=a").header("Authorization", "Bearer " + aya))
                .andExpect(status().isBadRequest());
    }

    private JsonNode chercher(String jeton, String terme) throws Exception {
        MvcResult resultat = mvc.perform(get("/api/v1/recherche")
                        .param("q", terme)
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(resultat.getResponse().getContentAsString());
    }

    private static String dans(long heures) {
        return Instant.now().plus(heures, ChronoUnit.HOURS).truncatedTo(ChronoUnit.SECONDS).toString();
    }

    private List<String> textes(JsonNode tableau) {
        List<String> valeurs = new ArrayList<>();
        for (JsonNode ligne : tableau) {
            valeurs.add(ligne.get("texte").asText());
        }
        return valeurs;
    }

    private List<String> noms(JsonNode tableau) {
        List<String> valeurs = new ArrayList<>();
        for (JsonNode ligne : tableau) {
            valeurs.add(ligne.has("nom") ? ligne.get("nom").asText() : ligne.get("titre").asText());
        }
        return valeurs;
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

    private String creerClub(String admin, String nom, boolean prive) throws Exception {
        return id(mvc.perform(post("/api/v1/clubs")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"%s","prive":%s}
                                """.formatted(nom, prive)))
                .andExpect(status().isOk())
                .andReturn());
    }

    private String creerFiliere(String admin, String nom) throws Exception {
        return id(mvc.perform(post("/api/v1/filieres")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"%s","niveau":"Licence 2"}
                                """.formatted(nom)))
                .andExpect(status().isOk())
                .andReturn());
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

    private String moi(String jeton) throws Exception {
        MvcResult resultat = mvc.perform(get("/api/v1/moi").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(resultat.getResponse().getContentAsString()).get("publicId").asText();
    }
}
