package com.ipnet.vibes.moderation;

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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ModerationIntegrationTest {

    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:moderation;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    Boite boite;

    @Test
    void importSignalementSanctionAnnonceEtAudit() throws Exception {
        String admin = jeton("admin@ipnet.local", "Admin1234");
        String filiere = id(mvc.perform(post("/api/v1/filieres")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Gestion","niveau":"Licence 1"}
                        """)).andExpect(status().isOk()).andReturn());

        String csv = """
                email,nom,prenom,role,filiere,groupe
                nina.admin@ipnet.local,Nina,Kofi,ETUDIANT,Gestion,
                kodjo.admin@ipnet.local,Kodjo,Mensah,ETUDIANT,Gestion,
                perdu@ipnet.local,X,Y,ETUDIANT,Inconnue,
                """;
        MockMultipartFile fichier = new MockMultipartFile("fichier", "comptes.csv", "text/csv", csv.getBytes());
        mvc.perform(multipart("/api/v1/imports/comptes").file(fichier).header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reussites").value(2))
                .andExpect(jsonPath("$.erreurs").value(1))
                .andExpect(jsonPath("$.lignes[2].statut").value("ERREUR"));

        String nina = inscrire(boite.jeton("nina.admin@ipnet.local"));
        String kodjo = inscrire(boite.jeton("kodjo.admin@ipnet.local"));
        String enseignant = inscrire(inviter(admin, "mawuena.admin@ipnet.local", "ENSEIGNANT", null));
        String ninaId = moi(nina);

        String publication = id(mvc.perform(post("/api/v1/publications")
                .header("Authorization", "Bearer " + nina)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"texte":"à signaler","visibilite":"ETABLISSEMENT"}
                        """)).andExpect(status().isOk()).andReturn());
        String signalement = id(mvc.perform(post("/api/v1/signalements")
                .header("Authorization", "Bearer " + kodjo)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"cibleType":"PUBLICATION","cibleId":"%s","motif":"propos injurieux"}
                        """.formatted(publication))).andExpect(status().isOk()).andReturn());

        mvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + nina)
                        .param("page", "0").param("size", "20"))
                .andExpect(jsonPath("$.contenu[?(@.type == 'SIGNALEMENT')].corps").value(hasItem("Un de vos contenus a été signalé.")))
                .andExpect(jsonPath("$.contenu[*].corps", not(hasItem(org.hamcrest.Matchers.containsString("kodjo.admin@ipnet.local")))));

        mvc.perform(post("/api/v1/signalements/" + signalement + "/prise-en-charge").header("Authorization", "Bearer " + nina))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/signalements/" + signalement + "/prise-en-charge").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_COURS"))
                .andExpect(jsonPath("$.rapporteurId").isNotEmpty());
        mvc.perform(post("/api/v1/signalements/" + signalement + "/sanctions")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"AVERTIR"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("AVERTIR"));
        mvc.perform(post("/api/v1/signalements/" + signalement + "/sanctions")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"AVERTIR"}
                                """))
                .andExpect(status().isConflict());

        String autre = id(mvc.perform(post("/api/v1/publications")
                .header("Authorization", "Bearer " + nina)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"texte":"à retirer","visibilite":"ETABLISSEMENT"}
                        """)).andExpect(status().isOk()).andReturn());
        String dossier = id(mvc.perform(post("/api/v1/signalements")
                .header("Authorization", "Bearer " + kodjo)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"cibleType":"PUBLICATION","cibleId":"%s","motif":"doublon"}
                        """.formatted(autre))).andExpect(status().isOk()).andReturn());
        mvc.perform(post("/api/v1/signalements/" + dossier + "/prise-en-charge").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/signalements/" + dossier + "/sanctions")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"SUPPRIMER"}
                                """))
                .andExpect(status().isOk());
        assertThat(textes(nina)).doesNotContain("à retirer").contains("à signaler");

        mvc.perform(post("/api/v1/annonces")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"Rentrée","message":"Cours lundi","prioritaire":true,"role":"ETUDIANT","filiereId":"%s"}
                                """.formatted(filiere)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/annonces").header("Authorization", "Bearer " + nina))
                .andExpect(jsonPath("$[0].titre").value("Rentrée"));
        mvc.perform(get("/api/v1/annonces").header("Authorization", "Bearer " + enseignant))
                .andExpect(jsonPath("$").isEmpty());

        mvc.perform(post("/api/v1/comptes/" + ninaId + "/suspension").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"nina.admin@ipnet.local","motDePasse":"Etudiant123"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("COMPTE_SUSPENDU"));
        mvc.perform(post("/api/v1/comptes/" + ninaId + "/activation").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
        jeton("nina.admin@ipnet.local", "Etudiant123");

        String bannir = id(mvc.perform(post("/api/v1/signalements")
                .header("Authorization", "Bearer " + kodjo)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"cibleType":"PUBLICATION","cibleId":"%s","motif":"récidive"}
                        """.formatted(publication))).andExpect(status().isOk()).andReturn());
        mvc.perform(post("/api/v1/signalements/" + bannir + "/prise-en-charge").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/signalements/" + bannir + "/sanctions")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"BANNIR_DEFINITIVEMENT"}
                                """))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"nina.admin@ipnet.local","motDePasse":"Etudiant123"}
                                """))
                .andExpect(status().isForbidden());

        String duKodjo = id(mvc.perform(post("/api/v1/publications")
                .header("Authorization", "Bearer " + kodjo)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"texte":"bruit","visibilite":"ETABLISSEMENT"}
                        """)).andExpect(status().isOk()).andReturn());
        String temporaire = id(mvc.perform(post("/api/v1/signalements")
                .header("Authorization", "Bearer " + enseignant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"cibleType":"PUBLICATION","cibleId":"%s","motif":"bruit"}
                        """.formatted(duKodjo))).andExpect(status().isOk()).andReturn());
        mvc.perform(post("/api/v1/signalements/" + temporaire + "/prise-en-charge").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/signalements/" + temporaire + "/sanctions")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"BANNIR_TEMPORAIREMENT","dureeHeures":2}
                                """))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"kodjo.admin@ipnet.local","motDePasse":"Etudiant123"}
                                """))
                .andExpect(status().isLocked());

        mvc.perform(get("/api/v1/audit")
                        .header("Authorization", "Bearer " + admin)
                        .param("page", "0").param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenu[*].action", hasItem("IMPORT_CSV")))
                .andExpect(jsonPath("$.contenu[*].action", hasItem("SANCTION_AVERTIR")))
                .andExpect(jsonPath("$.contenu[*].action", hasItem("COMPTE_SUSPENDU")))
                .andExpect(jsonPath("$.contenu[*].action", hasItem("CONNEXION")));
    }

    private List<String> textes(String jeton) throws Exception {
        MvcResult result = mvc.perform(get("/api/v1/fil")
                        .header("Authorization", "Bearer " + jeton)
                        .param("page", "0").param("size", "20"))
                .andExpect(status().isOk())
                .andReturn();
        List<String> textes = new ArrayList<>();
        json.readTree(result.getResponse().getContentAsString()).get("contenu").forEach(item -> textes.add(item.get("texte").asText()));
        return textes;
    }

    private String inviter(String admin, String email, String role, String filiereId) throws Exception {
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
        return json.readTree(invitation.getResponse().getContentAsString()).get("token").asText();
    }

    private String inscrire(String token) throws Exception {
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
        JsonNode noeud = json.readTree(result.getResponse().getContentAsString());
        return noeud.get("publicId").asText();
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
        private final List<String[]> messages = new ArrayList<>();

        @Override
        public synchronized void envoyer(String destinataire, String sujet, String corps) {
            messages.add(new String[] {destinataire, corps});
        }

        synchronized String jeton(String destinataire) {
            String corps = messages.stream()
                    .filter(message -> message[0].equals(destinataire))
                    .reduce((premier, suivant) -> suivant)
                    .orElseThrow()[1];
            return corps.substring(corps.lastIndexOf(' ') + 1).trim();
        }
    }
}
