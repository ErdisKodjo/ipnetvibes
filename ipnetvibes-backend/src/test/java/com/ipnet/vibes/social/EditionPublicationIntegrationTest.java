package com.ipnet.vibes.social;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A5 — édition de ses publications : l'auteur corrige son texte dans les
 * 15 minutes, un tiers ne peut pas, et l'horodatage de modification est
 * renvoyé dans le fil.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EditionPublicationIntegrationTest {

    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:edition;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Test
    void lauteurEditeDansLaFenetreEtLeTiersEstRefuse() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");
        String filiere = creerFiliere(admin);
        String aya = inscrire(admin, "aya.edition@ipnet.local", "ETUDIANT", filiere, null);
        String kodjo = inscrire(admin, "kodjo.edition@ipnet.local", "ETUDIANT", filiere, null);

        String publication = id(mvc.perform(post("/api/v1/publications")
                        .header("Authorization", "Bearer " + aya)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texte":"Annonce du campus","visibilite":"ETABLISSEMENT"}
                                """))
                .andExpect(status().isOk())
                .andReturn());

        // L'auteur corrige : le texte change et l'horodatage de modification apparaît.
        mvc.perform(patch("/api/v1/publications/" + publication)
                        .header("Authorization", "Bearer " + aya)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texte":"Annonce du campus (corrigée)"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.texte").value("Annonce du campus (corrigée)"))
                .andExpect(jsonPath("$.modifieLe").exists());

        // Un tiers ne peut pas modifier la publication d'un autre.
        mvc.perform(patch("/api/v1/publications/" + publication)
                        .header("Authorization", "Bearer " + kodjo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texte":"piratage"}
                                """))
                .andExpect(status().isForbidden());

        // Le fil (via cache ou base) porte la correction et la mention « modifié ».
        MvcResult fil = mvc.perform(get("/api/v1/fil?page=0&size=10")
                        .header("Authorization", "Bearer " + kodjo))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode contenu = json.readTree(fil.getResponse().getContentAsString()).get("contenu");
        boolean corrigee = false;
        for (JsonNode ligne : contenu) {
            if (publication.equals(ligne.get("publicId").asText())) {
                assertThat(ligne.get("texte").asText()).isEqualTo("Annonce du campus (corrigée)");
                assertThat(ligne.get("modifieLe").isNull()).isFalse();
                corrigee = true;
            }
        }
        assertThat(corrigee).as("la publication corrigée figure dans le fil").isTrue();
    }

    private String creerFiliere(String admin) throws Exception {
        MvcResult resultat = mvc.perform(post("/api/v1/filieres")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Génie logiciel","niveau":"Licence 2"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(resultat.getResponse().getContentAsString()).get("publicId").asText();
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

    private String id(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString()).get("publicId").asText();
    }
}
