package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.CommandeModeration;

import com.ipnet.vibes.repository.JetonRefreshRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.entity.TypeSanction;
import com.ipnet.vibes.service.interfaces.JetonsRevoques;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
public class BannirTemporairement implements CommandeModeration {

    private final UtilisateurRepository utilisateurs;
    private final JetonRefreshRepository jetons;
    private final JetonsRevoques revoques;
    private final Clock clock;

    public BannirTemporairement(UtilisateurRepository utilisateurs, JetonRefreshRepository jetons,
                                JetonsRevoques revoques, Clock clock) {
        this.utilisateurs = utilisateurs;
        this.jetons = jetons;
        this.revoques = revoques;
        this.clock = clock;
    }

    @Override
    public TypeSanction type() {
        return TypeSanction.BANNIR_TEMPORAIREMENT;
    }

    @Override
    public void executer(Cible cible, Instant fin) {
        utilisateurs.findByPublicId(cible.auteurId()).ifPresent(utilisateur -> utilisateur.verrouillerJusqua(fin));
        jetons.revoquerTous(cible.auteurId());
        revoques.revoquerCompte(cible.auteurId(), clock.instant());
    }
}
