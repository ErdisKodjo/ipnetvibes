package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Evenement;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface EvenementService {

    Evenement creer(String titre, String description, String lieu, Instant debut, Instant fin, int capacite);
    List<Evenement> visibles();
    Evenement lire(UUID id);
    Evenement publier(UUID id);
    Evenement terminer(UUID id);
    void inscrire(UUID id);

    /**
     * Export iCal des événements publiés à venir — amélioration A14 :
     * un membre ajoute le calendrier du campus à son agenda en un clic.
     */
    String ical();
}
