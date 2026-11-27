package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.service.impl.Session;

import com.ipnet.vibes.entity.RoleUtilisateur;
import java.util.UUID;

public interface InvitationService {

    String inviter(String email, RoleUtilisateur role, UUID filiereId, UUID groupeId);
    Session inscrire(String token, String motDePasse, String nom, String prenom);
}
