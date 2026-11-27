package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Utilisateur;

import java.util.List;
import java.util.UUID;

public interface LienParentService {

    void lier(UUID parentId, UUID etudiantId);

    List<Utilisateur> enfants();

    boolean lie(UUID parentId, UUID etudiantId);
}
