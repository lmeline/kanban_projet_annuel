# Architecture du backend : hexagonale, DDD, CQRS

Le backend combine trois idées qui se complètent : l'**architecture hexagonale** isole le métier de la
technique, le **DDD** structure ce métier en contextes et agrégats, et le **CQRS** sépare le chemin
d'écriture du chemin de lecture. Ce document explique comment chacune fonctionne concrètement dans le
projet.

Stack : Java 25, servlets Jakarta EE (WAR), base H2 via JDBC, Thymeleaf, Stripe, SMTP. Aucun framework
d'injection de dépendances ni d'ORM : tout est câblé et mappé à la main.

---

## 1. L'architecture hexagonale

### L'idée

Le cœur métier est placé au centre, et tout ce qui est technique (base de données, HTTP, Stripe, email)
gravite autour. Le centre ne connaît jamais l'extérieur : il expose des **ports** (des interfaces) et
l'extérieur fournit des **adaptateurs** (les implémentations). Comme le métier ne dépend que d'interfaces,
on peut changer une techno ou le tester sans y toucher.

Le code est découpé en **quatre couches** :

- **`domain`** — les règles métier pures (agrégats, value objects, ports du domaine). Ne dépend de rien.
- **`application`** — les use cases (commandes, requêtes, handlers). Dépend du domaine.
- **`infrastructure`** — les adaptateurs concrets (H2, Stripe, SMTP, outbox). Dépend de l'application/domaine.
- **`presentation`** — les servlets HTTP et objets de requête. Dépend de l'application/domaine.

La **règle de dépendance** est stricte : les flèches pointent toujours vers le centre. `infrastructure` et
`presentation` dépendent de `application`/`domain`, **jamais l'inverse**.

### Comment la dépendance inversée fonctionne, concrètement

C'est le point clé. Prenons `AddColumnCommandHandler` : il a besoin de lire et sauvegarder un tableau. Il
ne connaît **pas** H2 ; il déclare simplement un champ du type de l'interface :

```java
public final class AddColumnCommandHandler … {
    private final BoardRepository repository;   // une interface (port), pas H2
    …
    Board board = repository.findById(command.boardId())…
}
```

`BoardRepository` est une interface déclarée dans `domain/board/ports`. L'implémentation concrète,
`H2BoardRepository`, vit dans `infrastructure`. Au démarrage, la racine de composition (`AppContext`, voir
§4) crée le `H2BoardRepository` et le passe au constructeur du handler. À l'exécution, quand le handler
appelle `repository.findById(...)`, l'appel part vers l'implémentation H2 — **sans que le handler sache
qu'il parle à H2**.

La conséquence pratique : pour un test unitaire, on injecte un faux `BoardRepository` en mémoire, et le
handler fonctionne identiquement, sans base de données. C'est ça, l'inversion de dépendance : le sens de
l'appel (handler → base) est opposé au sens de la dépendance de code (l'implémentation H2 dépend de
l'interface du domaine, pas l'inverse).

### Deux détails du projet

- **Ports côté domaine ou application** : un port de persistance d'écriture est dans le domaine
  (`BoardRepository`), un port de lecture ou un service applicatif est dans l'application
  (`BoardQueryRepository`, `BoardMembershipChecker`). Les adaptateurs sont toujours en `infrastructure`.
- **Chaque port déclare sa propre exception d'échec** (`BoardRepository.RepositoryFailure`,
  `EmailSender.Failure`…), plutôt que d'emprunter celle d'un autre contexte.

---

## 2. Le Domain-Driven Design (DDD)

### Contextes bornés

Le métier est découpé en **cinq contextes** aux règles propres : `user`, `board`, `task`, `purchase`, et un
noyau partagé `shared`. Chaque contexte existe dans chaque couche (`domain/board`, `application/board`,
`infrastructure/board`…). Un contexte ne connaît pas les objets internes d'un autre.

### L'agrégat : la porte d'entrée du métier

Un **agrégat** est un groupe d'objets qui doivent rester cohérents ensemble, avec une **racine** qui est le
seul point d'entrée. Dans le projet : `User`, `Board` (qui contient ses `Column`, `TaskType`,
`BoardMember`), `Task` (qui contient ses `Comment`, `Attachment`), `BoardPurchase`.

On ne modifie **jamais** un objet interne directement ; on passe par une méthode de la racine, qui vérifie
les invariants avant d'agir. Concrètement, ajouter une colonne ressemble à ça :

```java
public ColumnId addColumn(Label label, Color color) {
    if (columns.size() >= MAX_COLUMN_NUMBER) throw new BoardException.MaxColumnReached(…);
    if (labelDéjàPris)  throw new BoardException.ColumnLabelAlreadyTaken(label);
    if (couleurDéjàPrise) throw new BoardException.ColumnColorAlreadyTaken(color);
    Column column = Column.create(label, color);
    columns.add(column);
    return column.id();
}
```

Le résultat : il est **impossible** de mettre un `Board` dans un état invalide, parce que la seule façon de
le muter passe par des méthodes qui protègent ses règles. L'autorisation suit le même principe :
`board.requireRole(userId, BoardRole.ADMIN)` lève une exception si l'utilisateur n'a pas le rang requis.

### Les value objects : valides par construction

Les données élémentaires ne sont pas des `String` nues mais des **value objects** immuables qui se valident
eux-mêmes à la construction : `Email`, `Color`, `Label`, `BoardId`, `Priority`, `HashedPassword`…

```java
Email email = Email.fromString("…");   // lève EmailException si le format est invalide
```

Comme un value object invalide ne peut pas exister, le reste du code n'a plus jamais à revérifier : si tu
tiens un `Email`, il est forcément bien formé. La validation est faite une fois, à la frontière.

### Les événements de domaine

Quand quelque chose de notable arrive, l'agrégat **produit un événement** qu'il garde dans une liste
interne. Par exemple `Task.assignUser(...)` ajoute un `TaskAssignedEvent`. Ces événements sont récupérés
plus tard via `pullEvents()` pour être relayés (voir le pattern outbox, document dédié).

### L'intégration entre contextes

Un contexte a parfois besoin d'un autre — mais **sans importer son agrégat**. Il passe par un port qu'il
déclare, et que l'infrastructure de l'autre contexte réalise. Exemple : supprimer une colonne ne doit pas
être possible si des tâches l'utilisent encore. Le contexte `board` déclare le port
`TaskDependenciesChecker` ; c'est `H2TaskRepository` (infrastructure du contexte `task`) qui l'implémente.
Le domaine `board` ne connaît donc que l'interface, jamais le contexte `task`. Seules des **identités**
(`BoardId`, `UserId`…) traversent la frontière, passées par valeur.

---

## 3. Le CQRS (séparation lecture / écriture)

### Pourquoi deux chemins

Le modèle d'écriture (les agrégats, avec leurs invariants) est parfait pour **modifier** l'état de façon
sûre, mais coûteux et rigide pour **afficher** : reconstituer un `Board` entier juste pour peupler une
carte est du gâchis. Le CQRS sépare donc les deux mondes.

### Le chemin d'écriture

Une action de modification suit toujours la même chaîne :

1. une **commande** (`AddColumnCommand`) décrit l'intention ;
2. un **handler** (`AddColumnCommandHandler`) l'orchestre : il charge l'agrégat via le **write repository**
   (`BoardRepository`), invoque la méthode métier (`board.addColumn(...)`), puis sauvegarde ;
3. l'agrégat fait respecter les règles ; le handler, lui, reste **mince** — il ne fait qu'enchaîner.

### Le chemin de lecture

Une lecture ne passe **jamais** par un agrégat :

1. une **requête** (`RetrieveUserTasksQuery`) ;
2. un **handler de lecture** qui délègue au **query repository** (`TaskQueryRepository`) ;
3. celui-ci exécute une **vue SQL** et mappe le résultat en **read model** — un objet plat, taillé pour
   l'affichage.

Chaque contexte a donc **deux ports distincts** : le write repository (`BoardRepository`) et le query
repository (`BoardQueryRepository`), avec deux implémentations séparées.

### Les read models sont taillés par écran

Comme un read model sert un écran précis, un même concept peut avoir **plusieurs projections**. Les tâches
en sont l'exemple : `TaskSummary` alimente la grille kanban d'un tableau (via la vue `list_tasks`), tandis
que `AssignedTaskSummary` alimente le dashboard (via la vue `list_user_tasks`), enrichi du nom du tableau,
du type et de la colonne — des informations que le dashboard ne peut pas déduire seul puisqu'il agrège des
tâches de plusieurs tableaux. Ce sont deux vues SQL et deux read models distincts, sans toucher au modèle
d'écriture. Ce sont les **vues SQL** qui portent le gros du travail (jointures, agrégation JSON des
colonnes/membres d'un tableau, comptage des commentaires), et un *row mapper* transforme chaque ligne en
read model.

---

## 4. Comment tout se met en route (la racine de composition)

Sans framework d'injection, c'est une classe qui assemble tout : **`AppContext`**, un
`ServletContextListener` déclenché au démarrage de l'application. Au boot, elle :

1. crée les adaptateurs concrets (`H2BoardRepository`, `StripeCheckoutGateway`, `CommonsEmailSender`…) ;
2. crée les handlers en leur **injectant** ces adaptateurs (via leurs constructeurs) ;
3. **enregistre** chaque handler comme attribut du `ServletContext`, par nom de classe ;
4. démarre les tâches de fond (le worker de l'outbox).

Ensuite, chaque servlet récupère son handler dans son `init()` en le lisant depuis le `ServletContext`. Le
graphe de dépendances est ainsi entièrement explicite dans un seul fichier — verbeux, mais sans « magie ».

---

## 5. Un exemple de bout en bout : ajouter une colonne

Pour voir les trois idées travailler ensemble, suivons une requête `POST` d'ajout de colonne :

1. **Présentation** — `AddColumnServlet` reçoit la requête HTTP, la désérialise en `AddColumnRequest`, la
   valide, puis la convertit en `AddColumnCommand` (`request.toCommand(...)`). Le payload HTTP (présentation)
   et la commande (application) sont deux objets distincts.
2. **Application** — `AddColumnCommandHandler` reçoit la commande. Il charge le `Board` via le port
   `BoardRepository` (dont l'implémentation réelle est `H2BoardRepository`, mais il l'ignore).
3. **Domaine** — le handler appelle `board.requireRole(...)` (autorisation) puis `board.addColumn(...)`
   (règles métier : limite de colonnes, unicité du label et de la couleur). Toutes les décisions sont
   prises **dans** l'agrégat.
4. **Persistance** — le handler appelle `repository.save(board)` ; l'adaptateur H2 écrit en base.
5. **Retour** — le nouvel identifiant de colonne remonte jusqu'à la servlet, qui répond en JSON. Si une
   règle a été violée, l'exception du domaine (`BoardException.…`) remonte et la servlet la traduit en code
   HTTP.

On y voit la traversée hexagonale (présentation → application → domaine → persistance), le DDD (l'agrégat
protège ses invariants) et le côté écriture du CQRS (commande → handler → agrégat → sauvegarde).

Le versant lecture, lui, court-circuite tout ça : `RetrieveBoardServlet` → handler de lecture →
`BoardQueryRepository` → vue SQL → read model, directement.

---

Le fonctionnement des événements de domaine (email d'assignation, création de tableau après paiement) est
expliqué dans **`pattern-outbox.md`**.
