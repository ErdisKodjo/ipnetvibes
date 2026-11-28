package com.ipnet.vibes.service.interfaces;

import java.time.Duration;

public interface StockageFichiers {

    String deposer(String dossier, String nom, byte[] contenu);

    byte[] lire(String cle);

    /** A9 — supprime un fichier du stockage (anonymisation d'un compte). */
    void supprimer(String cle);

    String lienSigne(String cle, Duration duree);
}
