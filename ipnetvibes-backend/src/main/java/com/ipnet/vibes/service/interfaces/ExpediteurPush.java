package com.ipnet.vibes.service.interfaces;

import java.util.UUID;

public interface ExpediteurPush {

    void envoyer(UUID destinataireId, String type, String titre, String corps);
}
