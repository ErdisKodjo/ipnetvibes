package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Annonce;
import java.util.List;
import java.util.UUID;

public interface AnnonceService {

    Annonce publier(String titre, String message, boolean prioritaire, RoleUtilisateur role, UUID filiereId, UUID groupeId);
    List<Annonce> visibles();
}
