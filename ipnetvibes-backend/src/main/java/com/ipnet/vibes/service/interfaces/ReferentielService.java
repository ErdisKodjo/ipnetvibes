package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Filiere;
import com.ipnet.vibes.entity.Groupe;
import java.util.List;
import java.util.UUID;

public interface ReferentielService {

    Filiere creerFiliere(String nom, String niveau);
    List<Filiere> filieres();
    Groupe creerGroupe(String nom, UUID filiereId);
}
