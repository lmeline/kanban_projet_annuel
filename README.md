# Kanban

Application web de gestion de tableaux Kanban collaboratifs, développée dans le cadre du projet annuel
ESGI. Le backend est écrit en **Java** selon une architecture **hexagonale / DDD / CQRS** avec un
**pattern outbox** pour les événements de domaine ; le frontend est rendu côté serveur (Thymeleaf) et
enrichi par du JavaScript bundlé.

> Les décisions d'architecture et leur implémentation sont détaillées dans **[ARCHITECTURE.md](ARCHITECTURE.md)**.

---

## But de l'application

Permettre à des équipes de s'organiser autour de **tableaux Kanban** : chaque tableau contient des
**colonnes** (les étapes d'un flux) et des **tâches** que l'on déplace de colonne en colonne. Les tâches
portent un type, une priorité, un assigné, des commentaires et des pièces jointes. Les tableaux sont
**collaboratifs** (plusieurs membres avec des rôles) et leur création est **payante** (paiement Stripe).

## Fonctionnalités

- **Comptes & authentification** : inscription, connexion (session serveur), mise à jour du profil,
  changement de mot de passe, suppression de compte. Recherche d'utilisateurs (pour les inviter).
- **Tableaux** : création via paiement Stripe, renommage, couleur, tri par activité récente sur le dashboard.
- **Colonnes** : ajout, renommage/couleur, suppression (protégée si des tâches en dépendent), réorganisation.
- **Types de tâche** : ajout, renommage/couleur, suppression (protégée si des tâches en dépendent).
- **Tâches** : création, renommage, description, changement de priorité, de type, de colonne (déplacement
  avec historique), (dé)assignation, suppression.
- **Collaboration** : membres du tableau avec rôles, commentaires, pièces jointes (upload de fichiers).
- **Notifications** : email automatique à l'assigné d'une tâche (envoi asynchrone via l'outbox).

## Rôles utilisateurs

Les rôles sont **par tableau** (un même utilisateur peut être OWNER d'un tableau et MEMBER d'un autre).
Hiérarchie : `MEMBER < ADMIN < OWNER`.

| Rôle | Peut faire |
|------|-----------|
| **OWNER** | tout ADMIN + gérer les membres (ajouter, retirer, changer les rôles) |
| **ADMIN** | tout MEMBER + gérer la structure du tableau (colonnes, types de tâche, infos du tableau) |
| **MEMBER** | travailler sur les tâches (créer, éditer, déplacer, assigner, commenter, joindre des fichiers) |

L'autorisation est vérifiée dans le domaine (`Board.requireRole(...)`) et, pour les actions sur les tâches,
via l'appartenance au tableau (`BoardMembershipChecker`).

---

## Stack technique

| | |
|---|---|
| Langage | Java **25** |
| Build | Maven (wrapper `./mvnw` fourni) |
| Packaging | **WAR** — conteneur **Jakarta EE 10** (Tomcat 10.1+ / 11) |
| Base de données | **H2** (fichier, mode MySQL) |
| Vues serveur | Thymeleaf |
| Frontend assets | Node/npm — Tailwind (CSS) + esbuild (JS) |
| Paiement | Stripe (Checkout + webhook) |
| Email | SMTP (Apache Commons Email) |

> Pas de serveur embarqué : l'application se déploie sur un Tomcat externe (ou via une configuration
> Tomcat dans l'IDE).

## Prérequis

- **JDK 25**
- **Node.js** + npm
- **Tomcat 10.1+ / 11** (Jakarta EE 10)
- (optionnel) la **CLI Stripe** pour tester le paiement en local

## Configuration

Créer `src/main/resources/application.properties` à partir de l'exemple :

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Puis renseigner :

- **H2** : `db.directory`, `db.username`, `db.password`, `h2.web.port`
- **SMTP** : `smtp.host`, `smtp.port`, `smtp.from`, `smtp.username`, `smtp.password`
- **Stripe** : `stripe.secret-key`, `stripe.publishable-key`, `stripe.webhook-secret`,
  `stripe.board-price-id`, `stripe.success-url`, `stripe.cancel-url`

> Les `success-url` / `cancel-url` doivent être des URLs **absolues non vides** (sinon Stripe refuse la session).

## Build & lancement

**1. Assets frontend** (génère `src/main/webapp/static/css` et `.../js`) :

```bash
npm install
npm run build          # build:css (Tailwind) + build:js (esbuild)
# ou en dev : npm run watch:css / npm run watch:js
```

**2. Backend** :

```bash
./mvnw package         # produit target/kanban-*.war
```

**3. Déploiement** : déployer le WAR sur Tomcat **au contexte racine** (`/`), ou lancer via une
configuration Tomcat de l'IDE (artefact *war exploded*). L'application est alors disponible sur
`http://localhost:8080` (dashboard : `/home`, authentification : `/auth`).

> Au démarrage, le schéma H2 est **recréé** (`db/00-teardown → 01-tables → 02-views → 03-seeds`) : la base
> est réinitialisée et re-semée à chaque boot (voir *Limitations connues*).

### Stripe en local

Le webhook doit être relayé vers l'application :

```bash
stripe listen --forward-to localhost:8080/api/payments/webhook
```

Reporter le `whsec_...` affiché dans `stripe.webhook-secret`. Si les clés sont partagées entre plusieurs
développeurs, forcer la CLI sur le bon compte : `stripe listen --api-key sk_test_<...> --forward-to ...`.

## Tests

Suite JUnit (domaine + application). Le plugin frontend casse `mvn test` (npm) ; contourner en invoquant
les goals directement :

```bash
./mvnw resources:resources compiler:compile resources:testResources compiler:testCompile surefire:test
```

## Structure du projet

Quatre couches (dépendances dirigées vers le domaine) × cinq contextes bornés :

```
src/main/java/fr/esgi/fx/kanban/
├── domain/          # cœur métier : agrégats, value objects, ports, événements
├── application/     # use cases : commands / queries / handlers, read models, listeners
├── infrastructure/  # adapters : H2, Stripe, SMTP, outbox, JdbcTemplate
├── presentation/    # servlets (API JSON + HTML), requests, middlewares
└── configuration/   # AppContext (composition root), config H2/Thymeleaf
```

Contextes : **user**, **board**, **task**, **purchase**, **shared** (kernel partagé : `Email`, `Color`,
`Label`, ports email, abstractions Command/Query…).

## Documentation

- **[ARCHITECTURE.md](ARCHITECTURE.md)** — décisions d'architecture et leur implémentation (Hexa / DDD / CQRS / Outbox).
- **[PAYMENT_FLOW.md](PAYMENT_FLOW.md)** — diagramme de séquence du flux paiement / création de tableau.
- **[MCD.md](MCD.md)** — modèle de données (diagramme entité-association).
- **[API.md](API.md)** — référence des endpoints.

## Limitations connues

- **Base réinitialisée à chaque démarrage** (scripts de schéma rejoués au boot) — les données, y compris
  les achats payés, ne survivent pas à un redémarrage.
- **Console H2 exposée** sur le réseau (`-webAllowOthers`).

Ces points sont issus d'une revue backend interne et restent à traiter.
