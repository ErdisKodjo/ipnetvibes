package com.ipnet.vibes.notification;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.ipnet.vibes.repository.AppareilPushRepository;
import com.ipnet.vibes.repository.PreferenceNotificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AppareilPushIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    AppareilPushRepository appareils;

    @Autowired
    PreferenceNotificationRepository preferences;

    @Test
    void enregistreRetireEtActiveLeCanalPush() throws Exception {
        String jetonAcces = connecter("admin@ipnet.local", "Admin1234").get("accessToken").asText();
        String jetonFcm = "jeton-fcm-test-" + UUID.randomUUID();

        mvc.perform(post("/api/v1/appareils")
                        .header("Authorization", "Bearer " + jetonAcces)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jeton":"%s","plateforme":"ANDROID"}
                                """.formatted(jetonFcm)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plateforme").value("ANDROID"))
                .andExpect(jsonPath("$.publicId").exists());

        assertThat(appareils.findByJeton(jetonFcm)).isPresent();
        UUID adminId = appareils.findByJeton(jetonFcm).orElseThrow().getUtilisateurId();
        assertThat(preferences.findByUtilisateurId(adminId)).isPresent();
        assertThat(preferences.findByUtilisateurId(adminId).orElseThrow().isPush()).isTrue();

        mvc.perform(put("/api/v1/notifications/preferences")
                        .header("Authorization", "Bearer " + jetonAcces)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":true,"push":true,"digest":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.push").value(true));

        mvc.perform(delete("/api/v1/appareils")
                        .header("Authorization", "Bearer " + jetonAcces)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jeton":"%s","plateforme":"ANDROID"}
                                """.formatted(jetonFcm)))
                .andExpect(status().isOk());

        assertThat(appareils.findByJeton(jetonFcm)).isEmpty();
    }

    private JsonNode connecter(String email, String motDePasse) throws Exception {
        String corps = mvc.perform(post("/api/v1/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","motDePasse":"%s"}
                                """.formatted(email, motDePasse)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return json.readTree(corps);
    }
}
