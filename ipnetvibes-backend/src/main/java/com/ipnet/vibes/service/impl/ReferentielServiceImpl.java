package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.ReferentielService;

import com.ipnet.vibes.entity.Filiere;
import com.ipnet.vibes.entity.Groupe;
import com.ipnet.vibes.repository.FiliereRepository;
import com.ipnet.vibes.repository.GroupeRepository;
import com.ipnet.vibes.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ReferentielServiceImpl implements ReferentielService {

    private final FiliereRepository filieres;
    private final GroupeRepository groupes;

    public ReferentielServiceImpl(FiliereRepository filieres, GroupeRepository groupes) {
        this.filieres = filieres;
        this.groupes = groupes;
    }

    @Transactional
    public Filiere creerFiliere(String nom, String niveau) {
        return filieres.save(new Filiere(nom.trim(), niveau.trim()));
    }

    @Transactional(readOnly = true)
    public List<Filiere> filieres() {
        return filieres.findAll();
    }

    @Transactional
    public Groupe creerGroupe(String nom, UUID filiereId) {
        Filiere filiere = filieres.findByPublicId(filiereId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "FILIERE_INCONNUE", "Filière introuvable"));
        return groupes.save(new Groupe(nom.trim(), filiere));
    }
}
