# ipnetvibes-mobile

Application mobile **Flutter 3** (Android 8+, iOS 13+) — phase P4 du plan de réalisation (lots 4.1 / sprints 6–8).

## Périmètre de la phase P4 (plan détaillé P0–P6)

- Navigation basse à cinq onglets : **Accueil, Académique, Messagerie, Notifications, Profil** (design system Flutter Material aux couleurs de la charte IPNETVIBES).
- Consommation de l'API `/api/v1` (auth JWT, rafraîchissement, pagination).
- Notifications push **Firebase Cloud Messaging** pour les événements clés (note publiée, devoir à J-1, rappel de cours, annonce officielle, message reçu).
- Résilience connectivité (risque R07) : cache local, consultation hors ligne des cours et de l'emploi du temps, synchronisation à la reconnexion.
- Publication beta : TestFlight / Play Console, APK interne en repli pour le groupe pilote (risque R09).

## État de l'application

Les cinq onglets de la phase P4 sont implémentés sur l'API `/api/v1` :

| Onglet | Contenu | Points d'API consommés |
| --- | --- | --- |
| **Accueil** | Fil d'actualité paginé (défilement infini), publication avec visibilité et média joint, réactions, commentaires (2 niveaux) | `GET/POST /fil`, `/publications`, … |
| **Académique** | Cours, devoirs + dépôt natif, notes, moyenne, emploi du temps | `GET /cours`, `/devoirs/{id}/rendus`, `/filieres/{id}/seances`, … |
| **Messagerie** | Conversations, annuaire, pièces jointes, SSE + repli | `/conversations`, `/annuaire`, … |
| **Notifications** | Liste, lecture, SSE + **push FCM** | `/notifications`, `/appareils` |
| **Profil** | Session, déconnexion (retrait du jeton push) | `GET /moi`, `POST /auth/deconnexion`, `DELETE /appareils` |

**Temps réel (COM-004/005)** : SSE (`/conversations/flux`, `/notifications/flux`) avec repli `/temps-reel`, plus push FCM hors application.

**Sprint 8 — push & beta**

- Enregistrement du jeton FCM via `POST /api/v1/appareils` (active le canal `push` côté API).
- Ouverture d'onglet selon le `type` (`NOTE_PUBLIEE` → Académique, `MESSAGE` → Messagerie, etc.).
- Signature release Android via `android/key.properties` (voir exemple).
- Sans `google-services.json`, l'app démarre quand même (SSE seul) ; le plugin Google Services n'est appliqué que si le fichier est présent.

## Configuration FCM

1. Créer un projet Firebase, ajouter l'app Android `com.ipnet.vibes.ipnetvibes_mobile` (et iOS si besoin).
2. Copier `android/app/google-services.json.example` → `android/app/google-services.json` (fichier réel Firebase).
3. Côté API : placer le JSON du **compte de service** Firebase et exporter `IPNET_FCM_CREDENTIALS=/chemin/service-account.json`.
4. Sans credentials API, les push sont journalisés (développement) ; les jetons appareils sont tout de même stockés.

## Signature & publication beta (R09)

```bash
# Android — keystore d'upload (une fois)
keytool -genkey -v -keystore android/keystore/ipnetvibes-upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias ipnetvibes
cp android/key.properties.example android/key.properties   # renseigner les mots de passe

flutter build apk --release          # APK interne groupe pilote
flutter build appbundle --release    # Play Console (piste interne / fermée)

# iOS — TestFlight (sur macOS avec certificat Apple)
flutter build ipa
```

Ne jamais committer `google-services.json`, `key.properties`, ni le keystore.

## Démarrage

```bash
flutter pub get
flutter run                    # émulateur ou appareil connecté
flutter analyze
flutter test
flutter build apk --release    # APK interne (repli groupe pilote)
```

L'URL de l'API est configurée dans `lib/core/api_client.dart` (`kApiBaseUrl` / `--dart-define=IPNET_API_URL=...`).
