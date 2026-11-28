package com.ipnet.vibes.shared;

import com.ipnet.vibes.service.impl.CacheMemoire;
import com.ipnet.vibes.service.impl.JetonsMemoire;
import com.ipnet.vibes.service.impl.LimiteurMemoire;
import com.ipnet.vibes.config.IpnetProperties;
import com.ipnet.vibes.utils.ChiffrementFichiers;
import com.ipnet.vibes.utils.SignatureFichier;
import com.ipnet.vibes.service.impl.StockageDisque;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DurcissementUnitaireTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-18T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void unDevoirEstIllisibleSurLeDisque(@TempDir Path repertoire) throws Exception {
        ChiffrementFichiers chiffrement = new ChiffrementFichiers(null, "test-secret-at-least-32-characters");
        StockageDisque stockage = stockage(repertoire, chiffrement);
        byte[] clair = "copie du devoir".getBytes(StandardCharsets.UTF_8);
        String cle = stockage.deposer("devoirs/demo", "copie.txt", clair);
        assertThat(stockage.lire(cle)).isEqualTo(clair);
        assertThat(chiffrement.estChiffre(Files.readAllBytes(repertoire.resolve(cle)))).isTrue();
        assertThat(Files.readAllBytes(repertoire.resolve(cle))).isNotEqualTo(clair);
    }

    @Test
    void unLienSigneExpire(@TempDir Path repertoire) {
        ChiffrementFichiers chiffrement = new ChiffrementFichiers(null, "test-secret-at-least-32-characters");
        SignatureFichier signature = signature();
        StockageDisque stockage = new StockageDisque(proprietes(repertoire), chiffrement, signature, clock);
        String cle = stockage.deposer("publications/demo", "note.txt", "bonjour".getBytes(StandardCharsets.UTF_8));
        String lien = stockage.lienSigne(cle, Duration.ofMinutes(10));
        long expiration = Long.parseLong(lien.split("exp=")[1].split("&")[0]);
        String sig = lien.substring(lien.indexOf("sig=") + 4);
        assertThat(signature.valide(cle, expiration, sig)).isTrue();
        assertThat(signature.valide(cle, clock.instant().minusSeconds(5).getEpochSecond(), sig)).isFalse();
    }

    @Test
    void lePlafondEtLaRevocationTiennentEnMemoire() {
        LimiteurMemoire limiteur = new LimiteurMemoire(clock);
        assertThat(limiteur.autoriser("auth:1", 2, Duration.ofMinutes(1))).isTrue();
        assertThat(limiteur.autoriser("auth:1", 2, Duration.ofMinutes(1))).isTrue();
        assertThat(limiteur.autoriser("auth:1", 2, Duration.ofMinutes(1))).isFalse();

        JetonsMemoire jetons = new JetonsMemoire(clock);
        UUID compte = UUID.randomUUID();
        jetons.revoquerJeton("jti-1", Duration.ofMinutes(15));
        assertThat(jetons.refuse("jti-1", compte, clock.instant())).isTrue();
        jetons.revoquerCompte(compte, clock.instant());
        assertThat(jetons.refuse("autre", compte, clock.instant().minusSeconds(1))).isTrue();
        assertThat(jetons.refuse("autre", compte, clock.instant().plusSeconds(1))).isFalse();

        CacheMemoire cache = new CacheMemoire(clock);
        cache.memoriser("fil:1", "[]", Duration.ofMinutes(2));
        assertThat(cache.lire("fil:1")).contains("[]");
        long avant = cache.version("fil");
        cache.invalider("fil");
        assertThat(cache.version("fil")).isEqualTo(avant + 1);
    }

    private StockageDisque stockage(Path repertoire, ChiffrementFichiers chiffrement) {
        return new StockageDisque(proprietes(repertoire), chiffrement, signature(), clock);
    }

    private SignatureFichier signature() {
        return new SignatureFichier(proprietes(Path.of("/tmp")), clock);
    }

    private static IpnetProperties proprietes(Path repertoire) {
        return new IpnetProperties(
                new IpnetProperties.Jwt("test-secret-at-least-32-characters", 15, 7),
                new IpnetProperties.Security(4, 5, 15, 100, 30),
                new IpnetProperties.Admin("admin@ipnet.local", "Admin1234", "Admin", "IPNET"),
                new IpnetProperties.Stockage(repertoire.toString(), ""),
                new IpnetProperties.Redis("", 6379),
                new IpnetProperties.Minio("", "ipnet", "ipnetminio", "ipnetvibes"),
                new IpnetProperties.Fcm(""));
    }
}
