package com.ipnet.vibes.shared;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.ipnet.vibes.service.interfaces.StockageFichiers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DurcissementIntegrationTest {

    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:durcissement;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        registry.add("ipnet.stockage.repertoire", () -> System.getProperty("java.io.tmpdir") + "/ipnetvibes-durci");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    StockageFichiers stockage;

    @Test
    void deconnexionRevoqueLeJetonDAcces() throws Exception {
        JsonNode session = connecter();
        String access = session.get("accessToken").asText();
        mvc.perform(get("/api/v1/moi").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/auth/deconnexion")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(session.get("refreshToken").asText())))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/moi").header("Authorization", "Bearer " + access))
                .andExpect(status().isForbidden());
    }

    @Test
    void lienSigneEtDevoirChiffre() throws Exception {
        byte[] clair = "copie du devoir".getBytes(StandardCharsets.UTF_8);
        String devoir = stockage.deposer("devoirs/demo", "copie.txt", clair);
        assertThat(stockage.lire(devoir)).isEqualTo(clair);
        byte[] brut = Files.readAllBytes(Path.of(System.getProperty("java.io.tmpdir"), "ipnetvibes-durci", devoir));
        assertThat(brut).isNotEqualTo(clair);

        byte[] note = "bonjour".getBytes(StandardCharsets.UTF_8);
        String cle = stockage.deposer("publications/demo", "note.txt", note);
        String admin = connecter().get("accessToken").asText();
        MvcResult lien = mvc.perform(get("/api/v1/fichiers/lien")
                        .header("Authorization", "Bearer " + admin)
                        .param("cle", cle))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").exists())
                .andReturn();
        String url = json.readTree(lien.getResponse().getContentAsString()).get("url").asText();
        mvc.perform(get(URI.create("http://localhost" + url)))
                .andExpect(status().isOk())
                .andExpect(result -> assertThat(result.getResponse().getContentAsByteArray()).isEqualTo(note));
        mvc.perform(get("/api/v1/fichiers/lien")
                        .header("Authorization", "Bearer " + admin)
                        .param("cle", devoir))
                .andExpect(status().isForbidden());
    }

    private JsonNode connecter() throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@ipnet.local","motDePasse":"Admin1234"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString());
    }
}
