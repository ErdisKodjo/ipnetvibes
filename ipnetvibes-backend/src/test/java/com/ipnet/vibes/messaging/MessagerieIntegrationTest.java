package com.ipnet.vibes.messaging;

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
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MessagerieIntegrationTest {

    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:messages;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Test
    void conversationPriveeGroupeLectureSaisieEtRepli() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");
        String filiere = id(mvc.perform(post("/api/v1/filieres")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Gestion","niveau":"Licence 1"}
                        """)).andExpect(status().isOk()).andReturn());
        String aya = inscrire(admin, "aya.msg@ipnet.local", filiere);
        String kodjo = inscrire(admin, "kodjo.msg@ipnet.local", filiere);
        String esi = inscrire(admin, "esi.msg@ipnet.local", filiere);
        String kodjoId = moi(kodjo);
        String esiId = moi(esi);

        String privee = id(mvc.perform(post("/api/v1/conversations")
                .header("Authorization", "Bearer " + aya)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"type":"PRIVEE","participantIds":["%s"]}
                        """.formatted(kodjoId))).andExpect(status().isOk()).andReturn());
        mvc.perform(post("/api/v1/conversations")
                        .header("Authorization", "Bearer " + aya)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"PRIVEE","participantIds":["%s"]}
                                """.formatted(kodjoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicId").value(privee));

        MvcResult envoi = mvc.perform(post("/api/v1/conversations/" + privee + "/messages")
                        .header("Authorization", "Bearer " + aya)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texte":"bonjour"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lu").value(false))
                .andReturn();
        String premierId = json.readTree(envoi.getResponse().getContentAsString()).get("publicId").asText();

        mvc.perform(get("/api/v1/conversations/" + privee + "/messages")
                        .header("Authorization", "Bearer " + esi)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/v1/conversations/" + privee + "/messages")
                        .header("Authorization", "Bearer " + kodjo)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenu[0].texte").value("bonjour"))
                .andExpect(jsonPath("$.contenu[0].lu").value(false));

        mvc.perform(get("/api/v1/conversations/temps-reel")
                        .header("Authorization", "Bearer " + kodjo)
                        .param("depuis", Instant.EPOCH.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.type == 'MESSAGE')].texte").value(hasItem("bonjour")));

        mvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + kodjo)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(jsonPath("$.contenu[?(@.type == 'MESSAGE')].corps").value(hasItem("bonjour")));

        mvc.perform(post("/api/v1/conversations/" + privee + "/lecture").header("Authorization", "Bearer " + kodjo))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/conversations/" + privee + "/messages")
                        .header("Authorization", "Bearer " + aya)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(jsonPath("$.contenu[0].lu").value(true));
        mvc.perform(get("/api/v1/conversations/temps-reel")
                        .header("Authorization", "Bearer " + aya)
                        .param("depuis", Instant.EPOCH.toString()))
                .andExpect(jsonPath("$[?(@.type == 'LECTURE')].conversationId").value(hasItem(privee)));

        mvc.perform(post("/api/v1/conversations/" + privee + "/saisie").header("Authorization", "Bearer " + kodjo))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/conversations/" + privee + "/saisie").header("Authorization", "Bearer " + aya))
                .andExpect(jsonPath("$[0].utilisateurId").value(kodjoId));

        mvc.perform(post("/api/v1/conversations/" + privee + "/messages")
                        .header("Authorization", "Bearer " + aya)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texte":"suite"}
                                """))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/conversations/" + privee + "/messages")
                        .header("Authorization", "Bearer " + kodjo)
                        .param("apres", premierId)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenu[0].texte").value("suite"));

        String groupe = id(mvc.perform(post("/api/v1/conversations")
                .header("Authorization", "Bearer " + aya)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"type":"GROUPE","titre":"Projet","participantIds":["%s","%s"]}
                        """.formatted(kodjoId, esiId))).andExpect(status().isOk()).andReturn());
        MockMultipartFile piece = new MockMultipartFile("fichier", "note.txt", "text/plain", "piece".getBytes());
        String messageFichier = id(mvc.perform(multipart("/api/v1/conversations/" + groupe + "/messages")
                        .file(piece)
                        .param("texte", "voici")
                        .header("Authorization", "Bearer " + aya))
                .andExpect(status().isOk())
                .andReturn());
        mvc.perform(get("/api/v1/conversations/messages/" + messageFichier + "/fichier")
                        .header("Authorization", "Bearer " + esi))
                .andExpect(status().isOk())
                .andExpect(content().bytes("piece".getBytes()));

        MvcResult flux = mvc.perform(get("/api/v1/conversations/flux")
                        .header("Authorization", "Bearer " + kodjo)
                        .accept(MediaType.TEXT_EVENT_STREAM))
                .andExpect(request().asyncStarted())
                .andReturn();
        flux.getRequest().getAsyncContext().complete();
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

    private String moi(String jeton) throws Exception {
        return json.readTree(mvc.perform(get("/api/v1/moi").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("publicId").asText();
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
    }
}
