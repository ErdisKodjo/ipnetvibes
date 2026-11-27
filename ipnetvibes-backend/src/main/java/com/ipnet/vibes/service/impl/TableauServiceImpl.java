package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.dto.response.TableauResponse;
import com.ipnet.vibes.entity.StatutCompte;
import com.ipnet.vibes.entity.StatutEvenement;
import com.ipnet.vibes.entity.StatutSignalement;
import com.ipnet.vibes.repository.AnnonceRepository;
import com.ipnet.vibes.repository.ConversationRepository;
import com.ipnet.vibes.repository.CoursRepository;
import com.ipnet.vibes.repository.EvenementRepository;
import com.ipnet.vibes.repository.FiliereRepository;
import com.ipnet.vibes.repository.PublicationRepository;
import com.ipnet.vibes.repository.SignalementRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.TableauService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TableauServiceImpl implements TableauService {

    private final UtilisateurRepository utilisateurs;
    private final FiliereRepository filieres;
    private final CoursRepository cours;
    private final PublicationRepository publications;
    private final SignalementRepository signalements;
    private final EvenementRepository evenements;
    private final ConversationRepository conversations;
    private final AnnonceRepository annonces;

    public TableauServiceImpl(UtilisateurRepository utilisateurs, FiliereRepository filieres, CoursRepository cours,
                              PublicationRepository publications, SignalementRepository signalements,
                              EvenementRepository evenements, ConversationRepository conversations, AnnonceRepository annonces) {
        this.utilisateurs = utilisateurs;
        this.filieres = filieres;
        this.cours = cours;
        this.publications = publications;
        this.signalements = signalements;
        this.evenements = evenements;
        this.conversations = conversations;
        this.annonces = annonces;
    }

    @Transactional(readOnly = true)
    public TableauResponse lire() {
        return new TableauResponse(
                utilisateurs.count(),
                utilisateurs.countByStatut(StatutCompte.ACTIF),
                utilisateurs.countByStatut(StatutCompte.SUSPENDU),
                filieres.count(),
                cours.count(),
                publications.count(),
                signalements.countByStatut(StatutSignalement.OUVERT),
                evenements.countByStatut(StatutEvenement.PUBLIE),
                conversations.count(),
                annonces.count()
        );
    }
}
