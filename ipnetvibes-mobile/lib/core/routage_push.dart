/// Associe le `type` d'une notification API à l'index d'onglet mobile.
///
/// Accueil=0, Académique=1, Messagerie=2, Notifications=3, Profil=4.
int ongletPourTypeNotification(String? type) {
  switch (type) {
    case 'MESSAGE':
      return 2;
    case 'NOTE_PUBLIEE':
    case 'RAPPEL_DEVOIR':
    case 'RAPPEL_SEANCE':
    case 'DEVOIR_RENDU':
      return 1;
    case 'ANNONCE':
    case 'RAPPEL_EVENEMENT':
    case 'SIGNALEMENT':
    case 'SANCTION':
      return 3;
    default:
      return 3;
  }
}
