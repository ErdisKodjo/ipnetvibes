package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.service.impl.Session;

public interface SessionService {

    Session connecter(String email, String motDePasse);
    Session rafraichir(String refreshToken);
    void deconnecter(String refreshToken, String authorization);
}
