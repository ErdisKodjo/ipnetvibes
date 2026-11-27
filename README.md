# IPNETVIBES

Réseau social scolaire et LMS interne de l'**iPNet Institute of Technology** — application web (Angular) et API (Spring Boot) dédiées à la vie académique et communautaire du campus. Projet réalisé **sans PHP ni LMS externe** (pas de Moodle).

> Le périmètre fonctionnel de référence est le backlog MoSCoW du dossier P0
> (`IPNETVIBES_P0_04_Backlog_Produit.xlsx` — 28 fonctionnalités, 4 chantiers transverses, ≈ 290 points).

## Contenu du dépôt

| Dossier / fichier | Contenu |
| --- | --- |
| `ipnetvibes-backend/` | API REST Spring Boot 3 / Java 21 — identité, LMS, social, messagerie, administration (`plan.md` pour le détail des phases) |
| `ipnetvibes-web/` | Application Angular 17 (standalone, signaux, OnPush) — 10 modules fonctionnels |
| `IPNETVIBES_diagrammes/` | 24 diagrammes Mermaid (sources `.mmd` + rendus `.svg`) : contexte, conteneurs, classes, séquences, états, déploiement |
| `IPNETVIBES_P0_*.docx/.pdf/.xlsx` | Dossier projet P0 : charte, gouvernance, registre des risques, backlog, cahier des exigences |
| `Cahier_des_charges_IPNETVIBES_V4.0_Enrichi.docx` | Cahier des charges fonctionnel V4.0 |
| `Plan_detaille_Phases_P0-P6_*.pdf` | Plan de réalisation détaillé |

## Stack

- **Backend** : Java 21, Spring Boot (Web MVC, Security, Data JPA, Validation, Actuator, Mail, Data Redis), Flyway, PostgreSQL 15, MinIO (S3), JWT (jjwt), springdoc-openapi, Testcontainers, JaCoCo (couverture ≥ 70 % exigée au `verify`).
- **Frontend** : Angular 17 (composants standalone, `signal`, `OnPush`), Tailwind-free CSS maison, Cypress (E2E), Karma/Jasmine (unitaire), axe-core + Lighthouse (audit accessibilité/performance via `npm run audit`).
- **Infrastructure** : Docker / Docker Compose (API, PostgreSQL, Redis, MinIO, nginx).

## Démarrage rapide

### Backend seul (développement)

```bash
cd ipnetvibes-backend
mvn spring-boot:run          # PostgreSQL attendu sur localhost:5432 (ipnet/ipnetvibes)
# ou tout en conteneurs :
docker compose up -d --build
```

- API : `http://localhost:8080/api/v1`
- Swagger : `http://localhost:8080/swagger-ui.html`
- Santé : `http://localhost:8080/actuator/health`

Sans `IPNET_REDIS_HOTE` ni `IPNET_MINIO_ENDPOINT`, la révocation des jetons, le cache et le stockage restent en mémoire / sur disque : aucun service externe n'est requis en développement.

### Frontend

```bash
cd ipnetvibes-web
npm ci
npm start                    # http://localhost:4200 (proxy à configurer vers l'API)
npm test                     # tests unitaires Karma
npm run e2e                  # parcours Cypress
npm run audit                # axe-core + Lighthouse sur les écrans publics
```

### Compose complet (API + PostgreSQL + Redis + MinIO + web)

```bash
cd ipnetvibes-backend
docker compose up -d --build
# web : http://localhost:8088
```

### Compte de démarrage

`admin@ipnet.local` / `Admin1234` — à remplacer en production par les variables `IPNET_ADMIN_EMAIL` et `IPNET_ADMIN_PASSWORD`. Le secret JWT de développement doit être remplacé par `IPNET_JWT_SECRET` (≥ 32 caractères) hors de la machine locale.

### Déploiement (profil `prod`)

1. Copier `ipnetvibes-backend/.env.example` → `.env` et renseigner des secrets forts.
2. Démarrer avec `SPRING_PROFILES_ACTIVE=prod` (le garde `SecuriteProduction` refuse JWT/admin/Redis/MinIO de développement).
3. Compose : `docker compose --env-file .env up -d --build` depuis `ipnetvibes-backend/`.
4. Vérifier `/actuator/health`, puis remplacer le compte admin initial et activer FCM (`IPNET_FCM_CREDENTIALS`) si le mobile est en beta.

## Variables d'environnement

| Variable | Rôle | Défaut |
| --- | --- | --- |
| `IPNET_DB_URL` | URL JDBC PostgreSQL | `jdbc:postgresql://localhost:5432/ipnetvibes` |
| `IPNET_DB_USER` / `IPNET_DB_PASSWORD` | identifiants base | `ipnet` / `ipnet` |
| `IPNET_JWT_SECRET` | secret de signature JWT (≥ 32 car.) | valeur de développement |
| `IPNET_ADMIN_EMAIL` / `IPNET_ADMIN_PASSWORD` | compte administrateur initial | `admin@ipnet.local` / `Admin1234` |
| `IPNET_REDIS_HOTE` / `IPNET_REDIS_PORT` | Redis (jetons révoqués, cache) | vide (en mémoire) |
| `IPNET_MINIO_ENDPOINT` / `IPNET_MINIO_ACCESS` / `IPNET_MINIO_SECRET` / `IPNET_MINIO_BUCKET` | stockage S3/MinIO | vide (disque local) |
| `IPNET_STOCKAGE` | répertoire de stockage disque | `./data/fichiers` |
| `IPNET_CHIFFREMENT_CLE` | clé AES-256 (Base64) des devoirs | vide |
| `IPNET_FCM_CREDENTIALS` | chemin du JSON compte de service Firebase (push) | vide (journal console) |

## Architecture

Monolithe modulaire unique ; les modules se parlent par événements Spring (`DevoirRendu`, `NotePubliee`, `SignalementCree`), jamais par appel direct du métier voisin. Les clients ne portent aucune règle métier.

```text
com.ipnet.vibes
  config        sécurité, OpenAPI, Redis, filtres (JWT, débit)
  entity        entités JPA (schéma validé par Flyway, Hibernate en validate)
  repository    dépôts Spring Data
  service       interfaces (cas d'usage et ports) + impl (ServiceImpl et adaptateurs)
  mapper        entité → DTO (aucune entité JPA exposée dans l'API)
  controller    API /api/v1
  dto           request / response
  exception     ApiException + JSON d'erreur global
  utils         JWT, hash, chiffrement, signature
```

Ordre des dépendances : `shared → identity → academic → social/messaging → notification → moderation`.
Les diagrammes complets sont dans `IPNETVIBES_diagrammes/` (sources Mermaid modifiables).

## Périmètre livré (phases backend, voir `ipnetvibes-backend/plan.md`)

1. **Identité** : invitation 7 j, inscription, connexion, refresh révocable, réinitialisation, verrouillage après 5 échecs.
2. **LMS Must** : cours, chapitres, ressources, devoirs horodatés, notes en brouillon puis publication, moyennes, séances + iCal, quiz auto-corrigés (QCM, trous, association, texte).
3. **Social & notifications** : publications, commentaires 2 niveaux, réactions, fil paginé, événements + rappels, notifications multi-canaux, tâches planifiées.
4. **Messagerie** : conversations privées/groupe, SSE temps réel, accusés de lecture, pièces jointes chiffrées.
5. **Administration & modération** : import CSV avec rapport, cycle de vie des comptes, signalements, commandes journalisées, annonces ciblées, audit.
6. **Durcissement** : Redis (révocation, cache), MinIO + URL signées + chiffrement, rate limit, Testcontainers, image Docker.
7. **Extensions V6–V15** : établissement, absences & appel, liens parents (lecture seule), sondages, groupes de travail, forum, stories 24 h, clubs, bibliothèque par filière, badges, tableau de bord statistiques.
8. **Push mobile** : enregistrement d'appareils FCM (`/appareils`), adaptateur Firebase (ou journal en dev) via `IPNET_FCM_CREDENTIALS`.

## Intégration continue

Le workflow GitHub Actions (`.github/workflows/ci.yml`) exécute à chaque push / PR :

- **backend** : `mvn -B verify` ( compilation, tests d'intégration H2, Testcontainers PostgreSQL si Docker disponible, contrôle de couverture JaCoCo ≥ 70 %) avec cache Maven ;
- **web** : `npm ci`, build de production Angular, tests unitaires Karma headless.

## License

Projet interne iPNet Institute of Technology — aucune licence open source n'a été définie à ce jour (voir le plan de gouvernance du dossier P0).
