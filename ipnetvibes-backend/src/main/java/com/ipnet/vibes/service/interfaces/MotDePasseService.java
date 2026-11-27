package com.ipnet.vibes.service.interfaces;

public interface MotDePasseService {

    void demander(String email);
    void reinitialiser(String token, String motDePasse);
}
