package com.ipnet.vibes.service.interfaces;

/**
 * Purge des données expirées — amélioration A10.
 *
 * Une tâche nocturne supprime les stories expirées depuis plus de 48 heures,
 * les invitations et jetons de réinitialisation expirés (ou déjà utilisés),
 * et les notifications de plus de 90 jours. Chaque passage journalise le
 * nombre d'enregistrements supprimés par catégorie.
 */
public interface PurgeService {

    /**
     * Exécute une passe de purge et renvoie le détail des suppressions.
     */
    RapportPurge purger();

    /**
     * Compteurs d'une passe de purge, journalisés à chaque exécution.
     *
     * @param stories           stories supprimées (expirées depuis plus de 48 h)
     * @param invitationsExpirées invitations supprimées (non utilisées, expirées)
     * @param invitationsUtilisées invitations supprimées (utilisées depuis plus de 48 h)
     * @param jetonsReinitialisation jetons de réinitialisation supprimés
     * @param notifications     notifications supprimées (plus de 90 jours)
     */
    record RapportPurge(long stories, long invitationsExpirées, long invitationsUtilisées,
                        long jetonsReinitialisation, long notifications) {

        public long total() {
            return stories + invitationsExpirées + invitationsUtilisées + jetonsReinitialisation + notifications;
        }
    }
}
