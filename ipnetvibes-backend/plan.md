# Plan d'implémentation — backend IPNETVIBES

API unique Spring Boot 3 / Java 21, monolithe modulaire, PostgreSQL 15.
Les clients Angular et Flutter ne portent aucune règle métier.
Contrat : `/api/v1`. Document de référence : `IPNETVIBES_diagrammes/architecture-backend.txt`.

## Décisions

- Un seul artefact Maven. Les modules sont des paquets Java, pas des dépôts séparés.
- Couches dans chaque module : `api` → `application` → `domain` ← `infrastructure`.
- Access token JWT 15 minutes. Refresh opaque, stocké hashé, révocable, 7 jours.
- Mot de passe bcrypt. Verrouillage après 5 échecs.
- Schéma géré par Flyway. Hibernate en `validate`.
- Fichiers derrière un port `StockageFichiers`. Disque local en développement, MinIO en production.
- Les modules se parlent par événement Spring (`DevoirRendu`, `NotePubliee`, `SignalementCree`), pas par appel direct du métier voisin.

## Arborescence

```text
com.ipnet.vibes
  config          sécurité, OpenAPI, Redis
  entity          entités JPA
  repository      dépôts Spring Data
  service
    interfaces    contrats des cas d'usage et ports
    impl          *ServiceImpl et adaptateurs
  mapper          entité vers DTO
  controller      API /api/v1
  dto
    request
    response
  exception       ApiException, JSON d'erreur
  utils           JWT, hash, chiffrement, signature
```

## Phases

### Phase 1 — Socle et identité (faite)

Objectif : un membre invité ouvre une session, et seulement lui.

- [x] Projet Spring Boot, Flyway, gestion d'erreurs JSON, OpenAPI, santé
- [x] Filières et groupes
- [x] Invitation 7 jours, inscription, connexion, refresh, déconnexion
- [x] Réinitialisation de mot de passe (lien 1 heure)
- [x] Verrouillage après 5 échecs
- [x] `GET /api/v1/moi`
- [x] Compte administrateur de démarrage
- [x] Tests d'intégration du parcours

Hors de cette phase : annuaire, profil détaillé, export des données, MinIO.

### Phase 2 — LMS Must

Objectif : le risque de charge R01 est couvert par le cœur académique.

- [x] Cours, chapitres, ressources
- [x] Devoir, dépôt horodaté, statut `A_RENDRE` / `RENDU` / `EN_RETARD` / `CORRIGE`
- [x] Note en brouillon, publication explicite, moyenne
- [x] Séances et export iCal
- [x] Quiz : QCM, trous, association, réponse courte, score immédiat
- [x] Événements `DevoirRendu` et `NotePubliee`
- [x] Port de stockage et adaptateur disque

### Phase 3 — Social et notifications

- [x] Publication, visibilité, commentaire sur deux niveaux, réaction
- [x] Fil paginé
- [x] Événement : brouillon, publié, terminé, inscription, rappel J-1
- [x] Notification in-app et préférences de canal
- [x] Adaptateur e-mail SMTP à la place du journal console
- [x] Tâches : rappel de devoir J-1, rappel de séance à 10 minutes, digest

### Phase 4 — Messagerie

- [x] Conversation privée et de groupe
- [x] WebSocket ou SSE, accusé de lecture, indicateur de saisie
- [x] Pièce jointe via le port de stockage
- [x] Repli possible vers un rafraîchissement court si le canal temps réel échoue

### Phase 5 — Administration et modération

- [x] Import CSV avec rapport ligne par ligne
- [x] Cycle de vie des comptes : activation, suspension
- [x] Signalement `OUVERT` → `EN_COURS` → `TRAITE`
- [x] Commandes supprimer, avertir, bannir, toutes journalisées
- [x] Annonce officielle ciblée par rôle, filière ou groupe
- [x] Journal d'audit des actions sensibles

### Phase 6 — Durcissement

- [x] Redis : jetons révoqués, cache d'emploi du temps et de fil
- [x] Adaptateur MinIO, URL signées, chiffrement des devoirs
- [x] Rate limit sur l'authentification
- [x] Testcontainers PostgreSQL, couverture métier ≥ 70 %
- [x] Image Docker et Compose complet (API, PostgreSQL, MinIO)

### Phase 7 — Extensions fonctionnelles et gamification (V6 à V15)

- [x] V6 Établissement : paramétrage établissement (nom, fuseau horaire, année académique)
- [x] V7 Absences & appel : gestion d'appel en cours en trois clics, consultation présence/absence
- [x] V8 Liens parents : liaison compte parent - étudiant, consultation des notes et emploi du temps en lecture seule
- [x] V9 Sondages : sondages rattachés aux publications, options multiples, vote unique
- [x] V10 Groupes de travail : création au sein d'un cours, gestion des membres
- [x] V11 Forum académique : questions et réponses par cours
- [x] V12 Stories : contenus éphémères expirant sous 24h
- [x] V13 Clubs : clubs ouverts et privés, adhésion, mur et publications de club
- [x] V14 Bibliothèque : documents partagés par filière
- [x] V15 Badges : catalogue de badges, attribution aux étudiants par enseignants/administrateurs
- [x] Statistiques et tableau de bord administrateur (comptes, cours, filières, publications, signalements)

### Phase 8 — Push mobile (FCM)

- [x] Enregistrement / retrait d'appareils (`POST` / `DELETE /api/v1/appareils`)
- [x] Activation automatique du canal `push` à l'enregistrement
- [x] Adaptateur FCM (compte de service via `IPNET_FCM_CREDENTIALS`) avec repli journal en développement
- [x] Charge utile `type` / `titre` / `corps` pour ouverture deep-link côté mobile

## Ordre des dépendances

```text
shared → identity → academic → notification
                 → social    → notification
                 → messaging → notification
                 → moderation
```

`academic` ne dépend pas de `notification`. Il publie un événement. Le listener choisit le canal.

## Critère de fin d'une phase

La phase est terminée quand les tests d'intégration du parcours passent, Flyway migre une base vide, Swagger décrit les nouvelles routes, et aucune entité JPA n'est exposée telle quelle.

## Lancer la phase 1

```text
mvn verify
docker compose up -d --build
```

Les tests tournent sur H2. Sans `IPNET_REDIS_HOTE` ni `IPNET_MINIO_ENDPOINT`, la révocation, le cache et les fichiers restent en mémoire et sur disque. Le lancement Compose démarre l'API, PostgreSQL, Redis et MinIO. Flyway migre la base au démarrage. Le test Testcontainers ne s'exécute que si Docker est accessible.

Compte de démarrage : `admin@ipnet.local` / `Admin1234`, à remplacer par les variables `IPNET_ADMIN_EMAIL` et `IPNET_ADMIN_PASSWORD`.
Le secret JWT de développement doit être remplacé par `IPNET_JWT_SECRET` (au moins 32 caractères) hors de la machine locale.
