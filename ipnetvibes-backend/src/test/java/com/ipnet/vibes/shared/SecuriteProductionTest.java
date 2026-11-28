package com.ipnet.vibes.shared;

import com.ipnet.vibes.config.IpnetProperties;
import com.ipnet.vibes.config.SecuriteProduction;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SecuriteProductionTest {

    @Test
    void refuseLesSecretsDeDeveloppement() {
        Set<String> erreurs = SecuriteProduction.verifier(proprietes(
                SecuriteProduction.JWT_DEV,
                "Admin1234",
                "",
                ""));
        assertThat(erreurs).anyMatch(e -> e.contains("JWT"));
        assertThat(erreurs).anyMatch(e -> e.contains("ADMIN_PASSWORD"));
        assertThat(erreurs).anyMatch(e -> e.contains("REDIS"));
        assertThat(erreurs).anyMatch(e -> e.contains("MINIO"));
    }

    @Test
    void accepteUneConfigurationSolide() {
        Set<String> erreurs = SecuriteProduction.verifier(proprietes(
                "cle-production-solide-au-moins-32-car",
                "MotDePasseFort!2026",
                "redis",
                "http://minio:9000"));
        assertThat(erreurs).isEmpty();
    }

    private static IpnetProperties proprietes(String jwt, String adminPassword, String redis, String minio) {
        return new IpnetProperties(
                new IpnetProperties.Jwt(jwt, 15, 7),
                new IpnetProperties.Security(12, 5, 15, 100, 30),
                new IpnetProperties.Admin("admin@campus.example", adminPassword, "Admin", "IPNET"),
                new IpnetProperties.Stockage("./data", ""),
                new IpnetProperties.Redis(redis, 6379),
                new IpnetProperties.Minio(minio, "ipnet", "secret", "ipnetvibes"),
                new IpnetProperties.Fcm(""));
    }
}
