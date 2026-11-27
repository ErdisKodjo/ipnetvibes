package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.DigestService;

import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.entity.LigneDigest;
import com.ipnet.vibes.repository.LigneDigestRepository;
import com.ipnet.vibes.service.interfaces.Courrier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DigestServiceImpl implements DigestService {

    private final LigneDigestRepository lignes;
    private final UtilisateurRepository utilisateurs;
    private final Courrier courrier;

    public DigestServiceImpl(LigneDigestRepository lignes, UtilisateurRepository utilisateurs, Courrier courrier) {
        this.lignes = lignes;
        this.utilisateurs = utilisateurs;
        this.courrier = courrier;
    }

    @Transactional
    public int envoyer() {
        Map<UUID, List<LigneDigest>> groupes = lignes.findAll().stream()
                .collect(Collectors.groupingBy(LigneDigest::getDestinataireId));
        groupes.forEach((destinataireId, contenu) -> utilisateurs.findByPublicId(destinataireId).ifPresent(destinataire -> {
            String corps = contenu.stream()
                    .map(ligne -> ligne.getTitre() + " — " + ligne.getCorps())
                    .collect(Collectors.joining("\n"));
            courrier.envoyer(destinataire.getEmail(), "Digest IPNETVIBES", corps);
            lignes.deleteAll(contenu);
        }));
        return groupes.size();
    }
}
