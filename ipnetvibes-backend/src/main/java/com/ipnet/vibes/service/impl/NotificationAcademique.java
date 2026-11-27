package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.NotificationService;

import com.ipnet.vibes.repository.UtilisateurRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationAcademique {

    private final NotificationService notifications;
    private final UtilisateurRepository utilisateurs;

    public NotificationAcademique(NotificationService notifications, UtilisateurRepository utilisateurs) {
        this.notifications = notifications;
        this.utilisateurs = utilisateurs;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void devoirRendu(EvenementsAcademiques.DevoirRendu evenement) {
        utilisateurs.findByEmail(evenement.emailEnseignant()).ifPresent(enseignant ->
                notifications.aviser(enseignant.getPublicId(), "DEVOIR_RENDU", "Devoir rendu",
                        evenement.emailEtudiant() + " a déposé « " + evenement.titre() + " »."));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notePubliee(EvenementsAcademiques.NotePubliee evenement) {
        utilisateurs.findByEmail(evenement.emailEtudiant()).ifPresent(etudiant ->
                notifications.aviser(etudiant.getPublicId(), "NOTE_PUBLIEE", "Note publiée",
                        "Votre note en " + evenement.cours() + " est " + evenement.valeur() + "."));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void avis(Avis avis) {
        notifications.aviser(avis.destinataireId(), avis.type(), avis.titre(), avis.corps());
    }
}
