# Outbox Pattern

Guarantees **at-least-once** delivery of domain events without a distributed commit: the event is written
to the `outbox` table **in the same transaction** as the aggregate mutation, then relayed asynchronously
by a scheduled worker.

## Write path (transactional)

1. the aggregate accumulates its `DomainEvent`s and exposes them via `pullEvents()`;
2. the write-side repository (e.g. `H2TaskRepository`) calls `OutboxWriter.write(conn, events)` **on the
   same `Connection`** as the `save` → either everything commits, or nothing does.

## Dispatch path (asynchronous)

3. `ScheduledOutboxWorker` (every 3 s, in batches of 50, ≤ 5 attempts) reads the unprocessed `outbox`
   rows and passes them to `OutboxDispatcher`;
4. `OutboxDispatcher` deserializes the payload and **routes by type** to the right listener;
5. `ScheduledOutboxCleaner` purges processed rows (> 30 days).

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

> Note: `DomainEvent` is serialized to JSON by an `ObjectMapper` (`payload` column), and its `type`
> (the class's simple name) is used for routing on the `OutboxDispatcher` side. These Jackson details are
> confined to the infrastructure.
