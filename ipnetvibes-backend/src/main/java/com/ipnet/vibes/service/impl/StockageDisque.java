package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.StockageFichiers;
import com.ipnet.vibes.utils.ChiffrementFichiers;
import com.ipnet.vibes.utils.SignatureFichier;

import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.config.IpnetProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.UUID;

@Component
@ConditionalOnExpression("'${ipnet.minio.endpoint:}'.isBlank()")
public class StockageDisque implements StockageFichiers {

    private final Path racine;
    private final ChiffrementFichiers chiffrement;
    private final SignatureFichier signature;
    private final Clock clock;

    public StockageDisque(IpnetProperties properties, ChiffrementFichiers chiffrement, SignatureFichier signature, Clock clock) {
        this.racine = Path.of(properties.stockage().repertoire()).toAbsolutePath().normalize();
        this.chiffrement = chiffrement;
        this.signature = signature;
        this.clock = clock;
    }

    @Override
    public void supprimer(String cle) {
        try {
            Files.deleteIfExists(resoudre(cle));
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "STOCKAGE", "Le fichier n'a pas pu être supprimé");
        }
    }

    @Override
    public String deposer(String dossier, String nom, byte[] contenu) {
        String propre = nom.replaceAll("[^a-zA-Z0-9._-]", "_");
        String cle = dossier + "/" + UUID.randomUUID() + "-" + propre;
        Path cible = resoudre(cle);
        try {
            Files.createDirectories(cible.getParent());
            Files.write(cible, chiffrement.proteger(dossier, contenu));
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "STOCKAGE", "Le fichier n'a pas pu être enregistré");
        }
        return cle;
    }

    @Override
    public byte[] lire(String cle) {
        try {
            return chiffrement.ouvrir(Files.readAllBytes(resoudre(cle)));
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.NOT_FOUND, "FICHIER_INTROUVABLE", "Fichier introuvable");
        }
    }

    @Override
    public String lienSigne(String cle, Duration duree) {
        if (cle.startsWith("devoirs/")) {
            throw new ApiException(HttpStatus.FORBIDDEN, "LIEN_REFUSE", "Un devoir chiffré ne s'ouvre pas par un lien public");
        }
        long expiration = clock.instant().plus(duree).getEpochSecond();
        String sig = signature.signer(cle, expiration);
        return "/api/v1/fichiers/signe?cle=" + URLEncoder.encode(cle, StandardCharsets.UTF_8)
                + "&exp=" + expiration + "&sig=" + sig;
    }

    private Path resoudre(String cle) {
        Path cible = racine.resolve(cle).normalize();
        if (!cible.startsWith(racine)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CHEMIN_INVALIDE", "Chemin de fichier refusé");
        }
        return cible;
    }
}
