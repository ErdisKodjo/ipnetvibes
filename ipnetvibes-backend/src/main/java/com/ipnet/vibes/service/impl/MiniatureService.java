package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Set;

/**
 * A7 — génération des miniatures. À l'upload d'une image, une miniature
 * de 640 pixels de large est produite à côté de l'original : le fil
 * charge la miniature, l'original ne part que sur demande. Sur le réseau
 * parfois limité d'un campus, c'est la première cause de lenteur réglée.
 */
@Service
public class MiniatureService {

    /** Largeur cible des miniatures du fil. */
    public static final int LARGEUR = 640;

    private static final Set<String> IMAGES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");

    /** Vrai si le type MIME est une image que le service sait réduire. */
    public boolean estUneImage(String typeMime) {
        return typeMime != null && IMAGES.contains(typeMime.toLowerCase());
    }

    /**
     * Produit la miniature JPEG de l'image donnée, 640 px de large (ou
     * l'originale si elle est plus étroite), hauteur proportionnelle.
     * Renvoie null si le contenu n'est pas une image lisible : la
     * miniature est un confort, jamais un blocage de l'upload.
     */
    public byte[] miniature(byte[] contenu) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(contenu));
            if (image == null || image.getWidth() <= LARGEUR) {
                return null;
            }
            int hauteur = Math.round(image.getHeight() * (LARGEUR / (float) image.getWidth()));
            BufferedImage reduite = new BufferedImage(LARGEUR, hauteur, BufferedImage.TYPE_INT_RGB);
            Graphics2D pinceau = reduite.createGraphics();
            try {
                pinceau.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                pinceau.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                pinceau.drawImage(image, 0, 0, LARGEUR, hauteur, null);
            } finally {
                pinceau.dispose();
            }
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            ImageIO.write(reduite, "jpeg", sortie);
            return sortie.size() < contenu.length ? sortie.toByteArray() : null;
        } catch (Exception exception) {
            return null;
        }
    }

    /** Type MIME servi pour les miniatures : toujours du JPEG. */
    public String typeMime() {
        return "image/jpeg";
    }

    /** Avertit en log qu'une miniature a échoué (jamais bloquant). */
    public void signalerEchec(String nomFichier) {
        // La miniature est un confort : un échec se remarque en audit
        // applicatif, pas côté utilisateur.
        org.slf4j.LoggerFactory.getLogger(MiniatureService.class)
                .debug("Miniature ignorée pour {}", nomFichier);
    }

    /** Erreur explicite si l'on demande la miniature d'un non-image. */
    public static ApiException pasDeMiniature() {
        return new ApiException(HttpStatus.NOT_FOUND, "MINIATURE_ABSENTE", "Ce média n'a pas de miniature");
    }
}
