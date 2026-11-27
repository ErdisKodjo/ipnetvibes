package com.ipnet.vibes.utils;

import com.ipnet.vibes.config.IpnetProperties;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.util.HexFormat;

@Component
public class SignatureFichier {

    private final byte[] secret;
    private final Clock clock;

    public SignatureFichier(IpnetProperties properties, Clock clock) {
        this.secret = properties.jwt().secret().getBytes(StandardCharsets.UTF_8);
        this.clock = clock;
    }

    public String signer(String cle, long expiration) {
        return hmac(cle + "." + expiration);
    }

    public boolean valide(String cle, long expiration, String signature) {
        if (expiration <= clock.instant().getEpochSecond() || signature == null) {
            return false;
        }
        byte[] attendu = signer(cle, expiration).getBytes(StandardCharsets.UTF_8);
        byte[] recu = signature.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(attendu, recu);
    }

    private String hmac(String charge) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(charge.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}
