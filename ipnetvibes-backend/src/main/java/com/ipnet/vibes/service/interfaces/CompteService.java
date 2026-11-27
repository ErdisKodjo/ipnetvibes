package com.ipnet.vibes.service.interfaces;

import java.util.UUID;

public interface CompteService {

    void suspendre(UUID id);
    void activer(UUID id);
    void retirer(String motDePasse);
}
