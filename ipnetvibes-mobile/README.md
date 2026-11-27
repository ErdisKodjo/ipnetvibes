# ipnetvibes-mobile

Application mobile **Flutter 3** (Android 8+, iOS 13+) — phase P4 du plan de réalisation (lot 4.1, sprints 6–7).

## Périmètre de la phase P4 (plan détaillé P0–P6)

- Navigation basse à cinq onglets : **Accueil, Académique, Messagerie, Notifications, Profil** (design system Flutter Material aux couleurs de la charte IPNETVIBES).
- Consommation de l'API `/api/v1` (auth JWT, rafraîchissement, pagination).
- Notifications push **Firebase Cloud Messaging** pour les événements clés (note publiée, devoir à J-1, rappel de cours, annonce officielle, message reçu).
- Résilience connectivité (risque R07) : cache local **Hive**, consultation hors ligne des cours et de l'emploi du temps, synchronisation à la reconnexion, compression des médias.
- Publication beta : TestFlight / Play Console, APK interne en repli pour le groupe pilote (risque R09).

## État de l'application

Les cinq onglets de la phase P4 sont implémentés sur l'API `/api/v1` :

| Onglet | Contenu | Points d'API consommés |
| --- | --- | --- |
| **Accueil** | Fil d'actualité paginé (défilement infini), publication rapide, réactions, commentaires et réponses (2 niveaux) | `GET/POST /fil`, `/publications`, `/publications/{id}/commentaires`, `/publications/{id}/reactions` |
| **Académique** | Liste des cours, détail (devoirs avec statut de rendu, notes publiées, moyenne), emploi du temps hebdomadaire groupé par jour | `GET /cours`, `/cours/{id}/devoirs`, `/cours/{id}/notes`, `/cours/{id}/moyenne`, `/filieres/{id}/seances` |
| **Messagerie** | Liste des conversations, historique paginé, envoi de texte, bulles alignées par auteur | `GET/POST /conversations`, `/conversations/{id}/messages` |
| **Notifications** | Liste paginée, marquage « lu » à l'appui, icônes par type | `GET /notifications`, `POST /notifications/{id}/lecture` |
| **Profil** | Identité de la session (`GET /moi`), rôle, déconnexion | `GET /moi`, `POST /auth/deconnexion` |

Résilience connectivité (risque R07) : le fil, les cours et l'emploi du temps sont mis en cache localement (SharedPreferences) et servis hors ligne avec une bannière d'avertissement ; le cache est vidé à la déconnexion (confidentialité, COM-006).

Reste pour les sprints 7–8 : notifications push FCM, sélecteur de fichiers natif pour les dépôts de devoirs et pièces jointes (`file_picker`), temps réel SSE sur la messagerie et les notifications, annuaire pour l'ouverture de conversations.

## Démarrage

```bash
flutter pub get
flutter run                    # émulateur ou appareil connecté
flutter build apk --release    # APK interne (repli groupe pilote)
```

L'URL de l'API est configurée dans `lib/core/api_client.dart` (`kApiBaseUrl`), à faire pointer vers l'environnement visé (staging ou production).
