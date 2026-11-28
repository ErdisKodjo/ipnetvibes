package com.ipnet.vibes.shared;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Vague 4 — A7 : miniature générée à l'upload d'une image (640 px de
 * large), servie par GET /medias/{id}/miniature, absente pour un
 * non-image. Le fil ne télécharge plus les originaux.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Vague4IntegrationTest {

    @DynamicPropertySource
    static void baseIsolee(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:vague4;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
    }

    @Autowired
    MockMvc mvc;

    @Test
    void lUploadDuneImageProduitUneMiniature() throws Exception {
        String jeton = jetonEtudiant();

        // Une publication, puis une image large de 2000 px.
        String publication = mvc.perform(post("/api/v1/publications")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType("application/json")
                        .content("""
                                {"texte":"Photo du tournoi","visibilite":"ETABLISSEMENT"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String publicationId = publication.replaceFirst(".*\"publicId\":\"([^\"]+)\".*", "$1");

        byte[] image = image(2000, 1200);
        String reponse = mvc.perform(multipart("/api/v1/publications/" + publicationId + "/medias")
                        .file(new MockMultipartFile("fichier", "tournoi.png", "image/png", image))
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String mediaId = reponse.replaceFirst(".*\"publicId\":\"([^\"]+)\".*", "$1");

        // La miniature est servie et fait 640 px de large.
        byte[] miniature = mvc.perform(get("/api/v1/medias/" + mediaId + "/miniature")
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        BufferedImage lue = ImageIO.read(new java.io.ByteArrayInputStream(miniature));
        assertThat(lue.getWidth()).isEqualTo(640);
        assertThat(lue.getHeight()).isEqualTo(384);
        // La miniature est bien plus légère que l'original.
        assertThat(miniature.length).isLessThan(image.length);

        // L'original reste téléchargeable à la demande.
        mvc.perform(get("/api/v1/medias/" + mediaId)
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk());
    }

    @Test
    void unNonImageNaPasDeMiniature() throws Exception {
        String jeton = jetonEtudiant("esi.miniature");
        String publication = mvc.perform(post("/api/v1/publications")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType("application/json")
                        .content("""
                                {"texte":"Le sujet du TD","visibilite":"ETABLISSEMENT"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String publicationId = publication.replaceFirst(".*\"publicId\":\"([^\"]+)\".*", "$1");

        String reponse = mvc.perform(multipart("/api/v1/publications/" + publicationId + "/medias")
                        .file(new MockMultipartFile("fichier", "sujet.pdf", "application/pdf",
                                "%PDF-1.4 contenu factice".getBytes()))
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String mediaId = reponse.replaceFirst(".*\"publicId\":\"([^\"]+)\".*", "$1");

        // Pas de miniature pour un PDF : réponse claire, pas d'erreur serveur.
        mvc.perform(get("/api/v1/medias/" + mediaId + "/miniature")
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isNotFound());
    }

    /** Fabrique une image PNG de la taille demandée. */
    private static byte[] image(int largeur, int hauteur) throws Exception {
        BufferedImage dessin = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_RGB);
        Graphics2D pinceau = dessin.createGraphics();
        try {
            pinceau.fillRect(0, 0, largeur, hauteur);
        } finally {
            pinceau.dispose();
        }
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ImageIO.write(dessin, "png", sortie);
        return sortie.toByteArray();
    }

    private String jetonEtudiant() throws Exception {
        return jetonEtudiant("aya.miniature");
    }

    private String jetonEtudiant(String pseudo) throws Exception {
        // L'administrateur crée une filière et invite un étudiant.
        String admin = mvc.perform(post("/api/v1/auth/connexion")
                        .contentType("application/json")
                        .content("""
                                {"email":"admin@ipnet.local","motDePasse":"Admin1234"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String jetonAdmin = admin.replaceFirst(".*\"accessToken\":\"([^\"]+)\".*", "$1");

        String filiere = mvc.perform(post("/api/v1/filieres")
                        .header("Authorization", "Bearer " + jetonAdmin)
                        .contentType("application/json")
                        .content("""
                                {"nom":"Filiere %s","niveau":"Licence 2"}
                                """.formatted(pseudo)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String filiereId = filiere.replaceFirst(".*\"publicId\":\"([^\"]+)\".*", "$1");

        String invitation = mvc.perform(post("/api/v1/auth/invitations")
                        .header("Authorization", "Bearer " + jetonAdmin)
                        .contentType("application/json")
                        .content("""
                                {"email":"%s@ipnet.local","role":"ETUDIANT","filiereId":"%s"}
                                """.formatted(pseudo, filiereId)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = invitation.replaceFirst(".*\"token\":\"([^\"]+)\".*", "$1");

        String session = mvc.perform(post("/api/v1/auth/inscription")
                        .contentType("application/json")
                        .content("""
                                {"token":"%s","motDePasse":"Etudiant123","nom":"MINIATURE","prenom":"AYA"}
                                """.formatted(token)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return session.replaceFirst(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }
}
