package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Etablissement;

public interface EtablissementService {

    Etablissement courant();

    Etablissement enregistrer(String nom, String fuseau, String annee);
}
