# ipnetvibes-mobile

Application mobile **Flutter 3** (Android 8+, iOS 13+) — phase P4 du plan de réalisation (lot 4.1, sprints 6–7).

## Périmètre de la phase P4 (plan détaillé P0–P6)

- Navigation basse à cinq onglets : **Accueil, Académique, Messagerie, Notifications, Profil** (design system Flutter Material aux couleurs de la charte IPNETVIBES).
- Consommation de l'API `/api/v1` (auth JWT, rafraîchissement, pagination).
- Notifications push **Firebase Cloud Messaging** pour les événements clés (note publiée, devoir à J-1, rappel de cours, annonce officielle, message reçu).
- Résilience connectivité (risque R07) : cache local **Hive**, consultation hors ligne des cours et de l'emploi du temps, synchronisation à la reconnexion, compression des médias.
- Publication beta : TestFlight / Play Console, APK interne en repli pour le groupe pilote (risque R09).

## État du squelette

Ce dossier contient la **charpente** de l'application (navigation 5 onglets, thème aux couleurs de la charte, client API avec intercepteur de rafraîchissement JWT, écran de connexion). Les écrans métier seront remplis progressivement pendant les sprints 6 et 7 conformément au plan.

## Démarrage

```bash
flutter pub get
flutter run                    # émulateur ou appareil connecté
flutter build apk --release    # APK interne (repli groupe pilote)
```

L'URL de l'API est configurée dans `lib/core/api_client.dart` (`kApiBaseUrl`), à faire pointer vers l'environnement visé (staging ou production).
