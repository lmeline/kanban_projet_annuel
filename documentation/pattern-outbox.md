# Le pattern Outbox dans le projet

Certaines actions doivent, en plus de modifier l'état, déclencher un **effet de bord** : assigner une
tâche envoie un email à l'assigné, confirmer un paiement crée le tableau acheté. Le pattern outbox permet
de le faire de façon **fiable** — sans jamais perdre ni dupliquer incorrectement l'effet. Ce document
explique le problème puis le fonctionnement, étape par étape, tel qu'il est implémenté ici.

---

## Le problème

L'état (en base H2) et l'effet de bord (email via SMTP, création de tableau) doivent rester cohérents. Or
il n'existe **pas de transaction commune** entre notre base et un service externe comme SMTP ou Stripe.
Deux approches naïves échouent :

- **Faire l'effet après le commit.** On sauvegarde, puis on envoie l'email. Si l'application crashe entre
  les deux, l'état est en base mais l'email ne part jamais : effet **perdu**.
- **Faire l'effet avant le commit.** On envoie l'email, puis on sauvegarde. Si la sauvegarde échoue et
  qu'on annule, l'email est déjà parti : effet **orphelin**, pour un état qui n'existe pas.

On ne peut pas non plus faire un « commit distribué » à cheval sur la base et SMTP/Stripe : ces services
ne participent pas à une transaction.

## L'idée

Au lieu d'exécuter l'effet tout de suite, on **écrit l'intention** (l'événement de domaine) dans une table
`outbox_events`, **dans la même transaction** que la modification de l'état. Un processus séparé lira cette
table plus tard et exécutera l'effet. On sépare ainsi « l'état a changé » de « l'effet a eu lieu », tout en
garantissant qu'ils sont cohérents : l'événement est enregistré si et seulement si l'état l'est aussi.

## Comment ça marche, étape par étape

### 1. L'agrégat produit l'événement

Quand une règle métier « intéressante » se produit, l'agrégat crée un événement et le garde dans une liste
interne. Par exemple, `Task.assignUser(...)` ajoute un `TaskAssignedEvent` à sa liste. L'agrégat expose
ensuite ces événements via `pullEvents()`, qui les retourne et vide la liste.

### 2. L'écriture est transactionnelle (le point crucial)

C'est ici que la cohérence se joue. Le repository d'écriture ne fait pas que sauvegarder l'agrégat : il
draine aussi ses événements vers l'outbox, **sur la même connexion JDBC**. Concrètement, dans
`H2TaskRepository.save(...)` :

1. on ouvre une transaction (une `Connection`) ;
2. on écrit les modifications de la tâche ;
3. on appelle `OutboxWriter.write(conn, task.pullEvents())` — avec **la même `conn`** ;
4. on commit.

Comme les deux écritures (l'état et l'événement) partagent la même transaction, elles sont **atomiques** :
soit tout est commité ensemble, soit rien. Il n'y a plus de fenêtre « état sauvé mais événement perdu ». À
ce stade, l'effet n'a pas encore eu lieu — il y a juste une ligne en attente dans `outbox_events`, qui
contient le type de l'événement, sa charge utile (JSON) et un compteur de tentatives.

### 3. Un worker relit l'outbox en tâche de fond

`ScheduledOutboxWorker` s'exécute périodiquement (démarré au boot par `AppContext`). À chaque tick, il lit
un lot de lignes **non encore traitées** et les traite une par une. Comme il tourne indépendamment de la
requête utilisateur, l'envoi d'email ou l'appel à un autre use case ne ralentit jamais la réponse HTTP.

### 4. Le dispatcher route selon le type

Pour chaque ligne, `OutboxDispatcher` lit le champ `type` (le nom de la classe d'événement), désérialise
le `payload` JSON en objet, et appelle **le bon listener** :

- un `TaskAssignedEvent` → `TaskAssignedListener` ;
- un `BoardPurchaseConfirmedEvent` → `BoardPurchaseConfirmedListener`.

### 5. Le listener exécute l'effet

- `TaskAssignedListener` relit l'état courant de la tâche et du destinataire (côté lecture), rend un
  template d'email, puis l'envoie via le port `EmailSender`. S'il constate que la tâche a été réassignée
  entre-temps, il ignore silencieusement l'événement devenu obsolète.
- `BoardPurchaseConfirmedListener` délègue au use case `CreateBoard` pour matérialiser le tableau acheté.

### 6. Marquage et nettoyage

Une fois l'effet réalisé sans erreur, la ligne est marquée comme traitée. Si le traitement échoue, le
compteur de tentatives augmente et la ligne sera retentée à un tick suivant ; au-delà d'un nombre maximum
de tentatives, elle part en « dead-letter » (elle n'est plus retentée, mais reste tracée). Enfin,
`ScheduledOutboxCleaner` purge périodiquement les lignes traitées les plus anciennes.

## Le point délicat : « au moins une fois » et l'idempotence

Ce mécanisme garantit qu'un événement est livré **au moins une fois** (*at-least-once*), pas exactement une
fois. Pourquoi ? Imaginons que le listener réussisse son effet, mais que l'application crashe **juste
avant** de marquer la ligne comme traitée : au redémarrage, le worker reverra la ligne et rejouera l'effet.

La conséquence est importante : **les listeners doivent tolérer d'être rejoués**. C'est pourquoi
`CreateBoard` est **idempotent** — il vérifie si le tableau existe déjà (grâce au `boardId` pré-généré au
moment de l'achat) et ne fait rien dans ce cas. Rejouer l'événement ne crée donc pas de doublon.

## Ce que ça apporte, et ce que ça coûte

Le pattern donne une **cohérence garantie** entre l'état et l'événement (même transaction), une
**résilience** aux pannes (les effets non réalisés sont rejoués depuis la table) et un **découplage** : on
peut ajouter un effet en écrivant un nouveau listener, sans toucher au use case qui émet l'événement.

En contrepartie, l'effet n'est pas instantané mais arrive avec un léger délai (cohérence *à terme*, le
temps du prochain tick), et chaque consommateur doit être écrit pour être idempotent. Un cas est
volontairement laissé en dehors de la transaction : l'enregistrement de l'historique de déplacement des
tâches (`TaskMovementRecorder`), jugé non critique, accepte une cohérence à terme.

---

Ce mécanisme est le pivot du flux paiement / création de tableau, décrit dans `PAYMENT_FLOW.md`, et
s'inscrit dans l'architecture générale expliquée dans `architecture-hexa-ddd-cqrs.md`.
