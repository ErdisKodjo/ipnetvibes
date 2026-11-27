package com.ipnet.vibes.identity;

import tools.jackson.databind.JsonNode;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    BoiteCourrier courrier;

    @Test
    void invitationInscriptionConnexionEtVerrouillage() throws Exception {
        String admin = connecter("admin@ipnet.local", "Admin1234").get("accessToken").asText();

        MvcResult filiere = mvc.perform(post("/api/v1/filieres")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Développement","niveau":"Licence 2"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String filiereId = json.readTree(filiere.getResponse().getContentAsString()).get("publicId").asText();

        mvc.perform(post("/api/v1/auth/invitations")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"aicha@ipnet.local","role":"ETUDIANT","filiereId":"%s"}
                                """.formatted(filiereId)))
                .andExpect(status().isOk());
        String token = dernierJeton();

        JsonNode session = connecterViaInscription(token);
        mvc.perform(get("/api/v1/moi").header("Authorization", "Bearer " + session.get("accessToken").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("aicha@ipnet.local"))
                .andExpect(jsonPath("$.role").value("ETUDIANT"))
                .andExpect(jsonPath("$.filiereId").value(filiereId));

        mvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(session.get("refreshToken").asText())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());

        mvc.perform(post("/api/v1/auth/deconnexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(session.get("refreshToken").asText())))
                .andExpect(status().isOk());

        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/v1/auth/connexion")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"email":"aicha@ipnet.local","motDePasse":"mauvais1"}
                                    """))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/v1/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"aicha@ipnet.local","motDePasse":"Etudiant123"}
                                """))
                .andExpect(status().isLocked());
    }

    @Test
    void reinitialisationDuMotDePasse() throws Exception {
        String admin = connecter("admin@ipnet.local", "Admin1234").get("accessToken").asText();
        mvc.perform(post("/api/v1/auth/invitations")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"koffi@ipnet.local","role":"ENSEIGNANT"}
                                """))
                .andExpect(status().isOk());
        connecterViaInscription(dernierJeton());

        mvc.perform(post("/api/v1/auth/mot-de-passe/oublie")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"koffi@ipnet.local"}
                                """))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/auth/mot-de-passe/reinitialiser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"%s","motDePasse":"Nouveau123"}
                                """.formatted(dernierJeton())))
                .andExpect(status().isOk());
        connecter("koffi@ipnet.local", "Nouveau123");
    }

    private JsonNode connecterViaInscription(String token) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"%s","motDePasse":"Etudiant123","nom":"Aicha","prenom":"Mensah"}
                                """.formatted(token)))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString());
    }

    private JsonNode connecter(String email, String motDePasse) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","motDePasse":"%s"}
                                """.formatted(email, motDePasse)))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString());
    }

    private String dernierJeton() {
        String corps = courrier.dernier();
        return corps.substring(corps.lastIndexOf(' ') + 1).trim();
    }

    @TestConfiguration
    static class CourrierTestConfig {
        @Bean
        @Primary
        BoiteCourrier boiteCourrier() {
            return new BoiteCourrier();
        }
    }

    static class BoiteCourrier implements Courrier {
        private final List<String> messages = new ArrayList<>();

        @Override
        public void envoyer(String destinataire, String sujet, String corps) {
            messages.add(corps);
        }

        String dernier() {
            assertThat(messages).isNotEmpty();
            return messages.get(messages.size() - 1);
        }
    }
}
