package com.ipnet.vibes.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ipnet")
public record IpnetProperties(Jwt jwt, Security security, Admin admin, Stockage stockage, Redis redis, Minio minio, Fcm fcm) {

    public IpnetProperties {
        if (fcm == null) {
            fcm = new Fcm("");
        }
    }

    public record Jwt(String secret, int accessMinutes, int refreshDays) {
    }

    public record Security(int bcryptCost, int lockAttempts, int lockMinutes, int rateLimit, int rateLimitSocial) {

        public Security {
            // A13 — valeur par défaut : 30 écritures sociales par minute et par utilisateur.
            if (rateLimitSocial <= 0) {
                rateLimitSocial = 30;
            }
        }
    }

    public record Admin(String email, String password, String nom, String prenom) {
    }

    public record Stockage(String repertoire, String cleChiffrement) {
    }

    public record Redis(String hote, int port) {
    }

    public record Minio(String endpoint, String accessKey, String secretKey, String bucket) {
    }

    /** Chemin du compte de service Firebase ; vide = journal console (développement). */
    public record Fcm(String credentials) {
    }
}
