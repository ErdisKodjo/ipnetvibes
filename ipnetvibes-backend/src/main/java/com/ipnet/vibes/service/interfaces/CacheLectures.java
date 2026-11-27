package com.ipnet.vibes.service.interfaces;

import java.time.Duration;
import java.util.Optional;

public interface CacheLectures {

    void memoriser(String cle, String valeur, Duration duree);

    Optional<String> lire(String cle);

    long version(String espace);

    void invalider(String espace);
}
