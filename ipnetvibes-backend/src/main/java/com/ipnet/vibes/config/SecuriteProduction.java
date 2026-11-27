package com.ipnet.vibes.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Refuse de démarrer en profil {@code prod} avec les secrets de développement.
 */
@Component
@Profile("prod")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecuriteProduction implements ApplicationRunner {

    public static final String JWT_DEV = "dev-only-secret-change-me-32bytes";
    public static final String JWT_COMPOSE = "change-me-in-production-32-characters";
    public static final String ADMIN_DEV = "Admin1234";

    private final IpnetProperties properties;

    public SecuriteProduction(IpnetProperties properties) {
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        Set<String> erreurs = verifier(properties);
        if (!erreurs.isEmpty()) {
            throw new IllegalStateException("Configuration production refusée : " + String.join(" ; ", erreurs));
        }
    }

    public static Set<String> verifier(IpnetProperties properties) {
        Set<String> erreurs = new LinkedHashSet<>();
        String secret = properties.jwt() == null ? "" : nullToEmpty(properties.jwt().secret());
        if (secret.length() < 32) {
            erreurs.add("IPNET_JWT_SECRET doit faire au moins 32 caractères");
        }
        if (JWT_DEV.equals(secret) || JWT_COMPOSE.equals(secret)) {
            erreurs.add("IPNET_JWT_SECRET ne doit pas rester une valeur de développement");
        }
        String motDePasse = properties.admin() == null ? "" : nullToEmpty(properties.admin().password());
        if (ADMIN_DEV.equals(motDePasse)) {
            erreurs.add("IPNET_ADMIN_PASSWORD ne doit pas rester Admin1234");
        }
        String redis = properties.redis() == null ? "" : nullToEmpty(properties.redis().hote());
        if (redis.isBlank()) {
            erreurs.add("IPNET_REDIS_HOTE est requis en production (révocation des jetons)");
        }
        String minio = properties.minio() == null ? "" : nullToEmpty(properties.minio().endpoint());
        if (minio.isBlank()) {
            erreurs.add("IPNET_MINIO_ENDPOINT est requis en production");
        }
        return erreurs;
    }

    private static String nullToEmpty(String valeur) {
        return valeur == null ? "" : valeur;
    }
}
