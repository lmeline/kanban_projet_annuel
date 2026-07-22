# Outbox Pattern

Guarantees **at-least-once** delivery of domain events without a distributed commit: the event is written
to the `outbox_events` table **in the same transaction** as the aggregate mutation, then relayed
asynchronously by a scheduled worker. This decouples "the state changed" from "the side effect happened"
(email, board creation) while keeping them consistent.

```mermaid
flowchart LR
    H["Command handler"]

    subgraph TX["① Write — one DB transaction"]
        direction TB
        AGG["Aggregate<br/>pullEvents()"]
        REPO["Write repository<br/>save() + OutboxWriter.write(conn, …)"]
        DT[("domain tables")]
        OBX[("outbox_events")]
        AGG --> REPO
        REPO --> DT
        REPO --> OBX
    end

    subgraph RELAY["② Async relay — scheduled worker"]
        direction TB
        W["ScheduledOutboxWorker<br/>poll unprocessed rows"]
        D["OutboxDispatcher<br/>route by event type"]
        L1["TaskAssignedListener<br/>→ send email"]
        L2["BoardPurchaseConfirmedListener<br/>→ CreateBoard (idempotent)"]
        W --> D
        D --> L1
        D --> L2
    end

    H --> AGG
    OBX -.->|poll| W
    CLEAN["ScheduledOutboxCleaner"] -.->|purge processed| OBX
```

**Why it works**

- **Atomicity (①)** — the event lands in `outbox_events` on the *same* `Connection` as the aggregate
  `save`. Either both commit or neither does; no "state saved but event lost" window.
- **Async & resilient (②)** — `ScheduledOutboxWorker` polls in batches (50, ≤ 5 attempts), hands rows to
  `OutboxDispatcher`, which deserializes the JSON payload and **routes by event type** to the listener.
- **At-least-once → idempotent consumers** — a row may be delivered more than once (retry after a crash),
  so listeners must tolerate replays: `CreateBoard` skips if the board already exists.
- **Cleanup** — `ScheduledOutboxCleaner` purges processed rows (older than 30 days).

## Classes

Structural view of the pieces involved.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB

    class DomainEvent {
        <<interface>>
    }
    class Task {
        <<aggregate root>>
        +pullEvents() List~DomainEvent~
    }
    class BoardPurchase {
        <<aggregate root>>
        +pullEvents() List~DomainEvent~
    }

    class H2Repository {
        <<abstract>>
        #JdbcTemplate database
    }
    class OutboxWriter {
        +write(Connection, List~DomainEvent~)
    }
    class H2TaskRepository {
        +save(Task) void
    }
    class H2BoardPurchaseRepository {
        +save(BoardPurchase) void
    }

    class ScheduledTask {
        <<abstract>>
        +start()
        +stop()
        #run()*
    }
    class ScheduledOutboxWorker {
        #run()
        -processOne(OutboxRow)
    }
    class ScheduledOutboxCleaner {
        #run()
    }
    class OutboxDispatcher {
        +dispatch(OutboxRow)
    }
    class OutboxRow {
        <<record>>
    }
    class JdbcTemplate
    class TaskAssignedListener
    class BoardPurchaseConfirmedListener

    Task ..|> DomainEvent : produces
    BoardPurchase ..|> DomainEvent : produces
    OutboxWriter --|> H2Repository
    H2TaskRepository --|> H2Repository
    H2BoardPurchaseRepository --|> H2Repository
    ScheduledOutboxWorker --|> ScheduledTask
    ScheduledOutboxCleaner --|> ScheduledTask

    H2TaskRepository --> OutboxWriter : outboxWriter
    H2BoardPurchaseRepository --> OutboxWriter : outboxWriter

    ScheduledOutboxWorker --> JdbcTemplate : database
    ScheduledOutboxWorker --> OutboxDispatcher : dispatcher
    ScheduledOutboxCleaner --> JdbcTemplate : database

    OutboxDispatcher --> TaskAssignedListener
    OutboxDispatcher --> BoardPurchaseConfirmedListener

    ScheduledOutboxWorker ..> OutboxRow : reads a batch
    OutboxDispatcher ..> OutboxRow : routes by type
```

> The `payload` column holds the `DomainEvent` serialized to JSON; its `type` (the class's simple name)
> drives the routing in `OutboxDispatcher`. These Jackson details stay confined to the infrastructure.
