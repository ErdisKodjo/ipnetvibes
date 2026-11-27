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
| **Accueil** | Fil d'actualité paginé (défilement infini), publication avec visibilité (établissement/filière/groupe/privé) et média joint, réactions, commentaires et réponses (2 niveaux) | `GET/POST /fil`, `/publications`, `/publications/{id}/commentaires`, `/publications/{id}/reactions`, `/publications/{id}/medias` |
| **Académique** | Liste des cours, détail (devoirs avec statut de rendu, **dépôt de rendu par sélecteur natif**, notes publiées, moyenne), emploi du temps hebdomadaire groupé par jour | `GET /cours`, `/cours/{id}/devoirs`, `POST /devoirs/{id}/rendus`, `/cours/{id}/notes`, `/cours/{id}/moyenne`, `/filieres/{id}/seances` |
| **Messagerie** | Liste des conversations, **ouverture via annuaire (recherche par email)**, historique paginé, envoi de texte et **pièces jointes**, temps réel : nouveaux messages et indicateur « le correspondant écrit… » | `GET/POST /conversations`, `/conversations/{id}/messages`, `/conversations/{id}/saisie`, `GET /annuaire` |
| **Notifications** | Liste paginée, marquage « lu » à l'appui, icônes par type, **rafraîchissement temps réel** et badge de non-lues sur l'onglet | `GET /notifications`, `POST /notifications/{id}/lecture`, `GET /notifications/flux` |
| **Profil** | Identité de la session (`GET /moi`), rôle, déconnexion | `GET /moi`, `POST /auth/deconnexion` |

**Temps réel (COM-004/005)** : `FluxTempsReel` consomme les deux flux SSE du backend (`/conversations/flux` pour les signaux MESSAGE/LECTURE/SAISIE, `/notifications/flux` pour les notifications in-app) avec rafraîchissement du jeton sur 401, et bascule automatiquement sur les endpoints de repli `/temps-reel` (sondage court) si le canal direct échoue, avant de retenter le flux — même stratégie de repli que l'application web.

Résilience connectivité (risque R07) : le fil, les cours et l'emploi du temps sont mis en cache localement (SharedPreferences) et servis hors ligne avec une bannière d'avertissement ; le cache est vidé à la déconnexion (confidentialité, COM-006).

Reste pour le sprint 8 : notifications push FCM (le temps réel in-app est couvert par le SSE), signature d'application et publication beta (TestFlight / Play Console, APK interne en repli — risque R09).

## Démarrage

```bash
flutter pub get
flutter run                    # émulateur ou appareil connecté
flutter build apk --release    # APK interne (repli groupe pilote)
```

L'URL de l'API est configurée dans `lib/core/api_client.dart` (`kApiBaseUrl`), à faire pointer vers l'environnement visé (staging ou production).
