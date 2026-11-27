package com.ipnet.vibes.utils;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class ChiffrementFichiers {

    private static final byte[] MAGIE = "IPN1".getBytes(StandardCharsets.US_ASCII);
    private static final int IV = 12;

    private final SecretKey cle;
    private final SecureRandom alea = new SecureRandom();

    public ChiffrementFichiers(String cleConfiguree, String secretJwt) {
        this.cle = new SecretKeySpec(octets(cleConfiguree, secretJwt), "AES");
    }

    public byte[] proteger(String dossier, byte[] contenu) {
        if (dossier.startsWith("devoirs")) {
            return chiffrer(contenu);
        }
        return contenu;
    }

    public byte[] ouvrir(byte[] contenu) {
        if (contenu.length > MAGIE.length + IV && commenceParMagie(contenu)) {
            return dechiffrer(contenu);
        }
        return contenu;
    }

    public boolean estChiffre(byte[] contenu) {
        return contenu.length > MAGIE.length && commenceParMagie(contenu);
    }

    private byte[] chiffrer(byte[] clair) {
        try {
            byte[] iv = new byte[IV];
            alea.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, cle, new GCMParameterSpec(128, iv));
            byte[] chiffre = cipher.doFinal(clair);
            ByteBuffer tampon = ByteBuffer.allocate(MAGIE.length + IV + chiffre.length);
            tampon.put(MAGIE);
            tampon.put(iv);
            tampon.put(chiffre);
            return tampon.array();
        } catch (Exception exception) {
            throw new IllegalStateException("Chiffrement impossible", exception);
        }
    }

    private byte[] dechiffrer(byte[] contenu) {
        try {
            ByteBuffer tampon = ByteBuffer.wrap(contenu);
            tampon.position(MAGIE.length);
            byte[] iv = new byte[IV];
            tampon.get(iv);
            byte[] chiffre = new byte[tampon.remaining()];
            tampon.get(chiffre);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, cle, new GCMParameterSpec(128, iv));
            return cipher.doFinal(chiffre);
        } catch (Exception exception) {
            throw new IllegalStateException("Déchiffrement impossible", exception);
        }
    }

    private static boolean commenceParMagie(byte[] contenu) {
        for (int i = 0; i < MAGIE.length; i++) {
            if (contenu[i] != MAGIE[i]) {
                return false;
            }
        }
        return true;
    }

    private static byte[] octets(String cleConfiguree, String secretJwt) {
        if (cleConfiguree != null && !cleConfiguree.isBlank()) {
            byte[] decode = Base64.getDecoder().decode(cleConfiguree);
            if (decode.length != 32) {
                throw new IllegalStateException("IPNET_CHIFFREMENT_CLE doit être 32 octets en Base64");
            }
            return decode;
        }
        try {
            return MessageDigest.getInstance("SHA-256").digest(secretJwt.getBytes(StandardCharsets.UTF_8));
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}
