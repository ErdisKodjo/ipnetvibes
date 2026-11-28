package com.ipnet.vibes.shared;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A13 — limitation de débit des écritures sociales : au-delà du quota par
 * utilisateur et par minute, l'API répond 429 et le message est clair.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DebitSocialIntegrationTest {

    /** Quota volontairement bas pour le test (la valeur réelle est 30/min). */
    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:debit-social;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        registry.add("ipnet.security.rate-limit-social", () -> "3");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Test
    void uneRafaleDEcrituresEstCoupeeAuQuota() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");
        String filiere = creerFiliere(admin);
        String aya = inscrire(admin, "aya.debit@ipnet.local", filiere);

        int acceptees = 0;
        for (int i = 0; i < 5; i++) {
            int statut = mvc.perform(post("/api/v1/publications")
                            .header("Authorization", "Bearer " + aya)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"texte":"Rafale %d","visibilite":"ETABLISSEMENT"}
                                    """.formatted(i)))
                    .andReturn().getResponse().getStatus();
            if (statut == 200) {
                acceptees++;
            }
        }
        // Le quota de test est de 3 par minute : les deux dernières rafales sont refusées.
        org.assertj.core.api.Assertions.assertThat(acceptees).isEqualTo(3);
    }

    private String creerFiliere(String admin) throws Exception {
        MvcResult resultat = mvc.perform(post("/api/v1/filieres")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Réseaux","niveau":"Licence 2"}
                                """))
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
}
