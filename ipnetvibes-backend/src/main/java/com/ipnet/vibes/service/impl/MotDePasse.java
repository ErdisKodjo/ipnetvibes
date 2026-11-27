package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;

public final class MotDePasse {

    private MotDePasse() {
    }

    public static void verifier(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8 || !contientLettre(motDePasse) || !contientChiffre(motDePasse)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "MOT_DE_PASSE_FAIBLE",
                    "Le mot de passe contient au moins 8 caractères, une lettre et un chiffre");
        }
    }

    private static boolean contientLettre(String valeur) {
        return valeur.chars().anyMatch(Character::isLetter);
    }

    private static boolean contientChiffre(String valeur) {
        return valeur.chars().anyMatch(Character::isDigit);
    }
}
