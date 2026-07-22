# Kanban

Application web de gestion de tableaux Kanban collaboratifs, développée dans le cadre du projet annuel
ESGI. Le backend est écrit en **Java** selon une architecture **hexagonale / DDD / CQRS** avec un
**pattern outbox** pour les événements de domaine ; le frontend est rendu côté serveur (Thymeleaf) et
enrichi par du JavaScript bundlé (Tailwind + esbuild).

Les tableaux sont **collaboratifs** (membres avec rôles), leur création est **payante** (paiement Stripe),
et l'assignation d'une tâche déclenche une **notification email**.

> La documentation complète (architecture, diagrammes, Javadoc) est dans le dossier **[`/documentation`](documentation)** — voir la section [Documentation](#documentation).

---

## Rôles utilisateurs

Les rôles sont **par tableau** (hiérarchie `MEMBER < ADMIN < OWNER`) :

| Rôle | Peut faire |
|------|-----------|
| **OWNER** | tout ADMIN + gérer les membres (ajouter, retirer, changer les rôles) |
| **ADMIN** | tout MEMBER + gérer la structure (colonnes, types de tâche, infos du tableau) |
| **MEMBER** | travailler sur les tâches (créer, éditer, déplacer, assigner, commenter, joindre des fichiers) |

---

## Stack technique

| | |
|---|---|
| Langage | Java **25** (JDK 25 requis) |
| Build back | Maven (wrapper `./mvnw` fourni) |
| Packaging | **WAR** — conteneur **Jakarta EE 10** (Tomcat 10.1+ / 11) |
| Base de données | **H2** (fichier, mode MySQL) |
| Vues serveur | Thymeleaf |
| Build front | Node.js + npm — Tailwind (CSS) + esbuild (JS) |
| Paiement | Stripe (Checkout + webhook) |
| Email | SMTP (Apache Commons Email) |

---

## Bibliothèques

**Java (backend)** — dépendances Maven :

| Bibliothèque | Rôle |
|---|---|
| **H2** | base de données embarquée |
| **HikariCP** | pool de connexions JDBC |
| **Jackson** (`jackson-databind`) | sérialisation / désérialisation JSON |
| **jBCrypt** | hachage bcrypt des mots de passe |
| **uuid-creator** | génération d'identifiants (UUID) |
| **Thymeleaf** | moteur de templates (pages HTML + emails) |
| **Apache Commons Email** (`commons-email2-jakarta`) | envoi d'emails SMTP |
| **Stripe Java** | SDK de paiement (Checkout + webhook) |
| **Jakarta Servlet API** | socle servlets (fourni par le conteneur) |
| **Jakarta WS-RS API** | codes de statut HTTP (`Response.Status`) |
| **JUnit Jupiter** | tests (portée test) |

**JavaScript (frontend)** — dépendances npm :

| Bibliothèque | Rôle |
|---|---|
| **Tiptap** (`@tiptap/*`) | éditeur de texte riche (descriptions de tâches) |
| **lowlight** + **highlight.js** | coloration syntaxique dans l'éditeur |
| **SortableJS** | glisser-déposer (tâches, colonnes) |
| **Tailwind CSS** | framework CSS (build) |
| **esbuild** | bundler JavaScript (build) |
| **PostCSS** (+ `postcss-import`, `autoprefixer`) | traitement CSS (build) |

---

## Prérequis

- **JDK 25**
- **Node.js** + npm
- **Tomcat 10.1+ / 11** (Jakarta EE 10), ou un IDE avec une configuration Tomcat
- **Stripe CLI** (pour relayer les webhooks de paiement en local — voir §3)
- Un **compte Stripe de test** et un **compte SMTP** (les secrets sont fournis à part — voir §2)

---

## Installation & configuration

### 1. Récupérer le projet

```bash
git clone <url-du-dépôt>
cd kanban
```

### 2. Configuration — `application.properties` et secrets

L'application lit sa configuration depuis `src/main/resources/application.properties`, qui **n'est pas
versionné**. Il faut le créer à partir du modèle fourni :

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Il reste ensuite à **renseigner les valeurs**. Les clés à remplir :

- **Base H2** : `db.directory`, `db.username`, `db.password`, `h2.web.port`
- **SMTP** : `smtp.host`, `smtp.port`, `smtp.from`, `smtp.username`, `smtp.password`
- **Stripe** : `stripe.secret-key`, `stripe.publishable-key`, `stripe.webhook-secret`,
  `stripe.board-price-id`, `stripe.success-url`, `stripe.cancel-url`

> **Les secrets (identifiants base, SMTP, clés Stripe) sont fournis dans un document séparé.** Recopiez-les
> dans votre `application.properties`. Le `stripe.webhook-secret` fait exception : il est généré à l'étape 3.

> ⚠️ `stripe.success-url` et `stripe.cancel-url` doivent être des **URLs absolues non vides** (ex.
> `http://localhost:8080/payments/success`), sinon Stripe refuse d'ouvrir la session de paiement.

### 3. Stripe CLI (webhooks de paiement)

La confirmation de paiement passe par un **webhook** Stripe. En local, la Stripe CLI relaie les événements
de Stripe vers l'application.

**Installation :**

Télécharger l'utilitaire à cette adresse : https://docs.stripe.com/stripe-cli/install

**Lancer le relais** sans `stripe login`, en s'authentifiant directement avec la **clé secrète** du
projet (la même que `stripe.secret-key`) :

```bash
stripe listen --api-key sk_test_<votre_clé_secrète> --forward-to localhost:8080/api/payments/webhook
```

> Pourquoi `--api-key` plutôt que `stripe login` ? Cela force la CLI à écouter les événements du **bon
> compte** (celui de la clé de l'app). Sans ça, si plusieurs personnes partagent les clés mais sont
> connectées à des comptes différents, les événements partent chez la mauvaise personne.

Au démarrage, la commande affiche un secret de webhook de la forme `whsec_...`. **Copiez-le dans
`stripe.webhook-secret`** de votre `application.properties`. Ce secret **change à chaque session** de
`stripe listen` : pensez à le remettre à jour (et à redéployer, voir §6) si vous relancez la CLI.

### 4. Dépendances & build front

Le CSS et le JS sont générés dans `src/main/webapp/static/` par npm :

```bash
npm install
npm run build          # build:css (Tailwind) + build:js (esbuild)
```

En développement, pour reconstruire automatiquement à chaque modification :

```bash
npm run watch:css      # dans un terminal
npm run watch:js       # dans un autre
```

### 5. Build back

```bash
./mvnw package         # produit target/kanban-*.war
```

### 6. Lancement

**Installer Tomcat** (11 / Jakarta EE 10) s'il ne l'est pas déjà, puis le configurer dans l'IDE avec un
artefact **war exploded** pointant sur le contexte racine **`/`**. L'application est alors disponible sur
`http://localhost:8080` :

- authentification : `/auth`
- dashboard : `/home`

> À la **première exécution**, la base H2 est créée et peuplée (`db/01-tables → 02-views → 03-seeds`).
> Ensuite elle **persiste** d'un redémarrage à l'autre : le schéma et les données ne sont **pas**
> réinitialisés au boot.

**Réinitialiser la base** — pour repartir de zéro (recréer le schéma et re-semer), supprimez les fichiers
de la base puis relancez l'application. Le chemin exact est affiché dans les logs au démarrage
(`H2 fichier : …`) ; par défaut, il s'agit de `~/<db.directory>.mv.db` (plus un éventuel
`~/<db.directory>.trace.db`) :

```bash
rm ~/<db.directory>.mv.db ~/<db.directory>.trace.db 2>/dev/null
```

> **Artefact IDE (IntelliJ/Tomcat)** : Tomcat sert une *copie* des ressources empaquetées dans l'artefact.
> Après avoir modifié `application.properties` ou un template, il faut **rebuild + redéployer** l'artefact,
> sinon vous testez l'ancienne version.

### 7. Récapitulatif de l'ordre de démarrage

1. `application.properties` créé et rempli (§2)
2. `stripe listen …` lancé, `whsec_...` reporté dans `application.properties` (§3)
3. `npm install && npm run build` (§4)
4. `./mvnw package` (§5)
5. déploiement Tomcat, puis ouvrir `http://localhost:8080/auth` (§6)

---

## Tests

Suite JUnit (domaine + application). Le plugin frontend casse `mvn test` (il tente un `npm install`) ;
contourner en invoquant les goals directement :

```bash
./mvnw resources:resources compiler:compile resources:testResources compiler:testCompile surefire:test
```

---

## Documentation

Toute la documentation est regroupée dans le dossier **[`/documentation`](documentation)** :

- **Javadoc** — `documentation/javadoc/` (générée ; ouvrir `index.html`).
- **Présentations architecturales** :
  - `documentation/architecture-hexa-ddd-cqrs.md` — fonctionnement de l'architecture hexagonale, du DDD et
    du CQRS dans le projet.
  - `documentation/pattern-outbox.md` — fonctionnement du pattern outbox (livraison fiable des événements).
- **Diagrammes** — `documentation/diagrams/` (Mermaid : contextes, modèle de domaine, séquences, etc.).

À la racine, en complément : `ARCHITECTURE.md` (synthèse), `PAYMENT_FLOW.md` (séquence paiement),
`MCD.md` (modèle de données), `API.md` (endpoints).

---

## Structure du projet

Quatre couches (dépendances dirigées vers le domaine) × cinq contextes bornés :

```
src/main/java/fr/esgi/fx/kanban/
├── domain/          # cœur métier : agrégats, value objects, ports, événements
├── application/     # use cases : commands / queries / handlers, read models, listeners
├── infrastructure/  # adapters : H2, Stripe, SMTP, outbox, JdbcTemplate
├── presentation/    # servlets (API JSON + HTML), requests, middlewares
└── configuration/   # AppContext (composition root), config H2 / Thymeleaf
```

Contextes : **user**, **board**, **task**, **purchase**, **shared** (kernel partagé).

## Annexes 

Lien vers la maquette figma du projet (view only) : https://www.figma.com/design/9qTlFAzEFiWI4BN33fRstl/Kanban?node-id=0-1&t=VYLLcDN0WWSMna2t-1
