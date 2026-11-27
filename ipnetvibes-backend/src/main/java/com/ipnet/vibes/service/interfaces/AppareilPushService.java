package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.AppareilPush;

public interface AppareilPushService {

    AppareilPush enregistrer(String jeton, String plateforme);

    void retirer(String jeton);
}
