# Shared Kernel

The abstractions every context builds on, but that no use-case diagram shows on its own: the CQRS
building blocks (`application/shared`) and the transverse domain vocabulary (`domain/shared`).

## Application — CQRS building blocks & ports

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB

    class Command {
        <<interface>>
    }
    class CommandHandler~C~ {
        <<interface>>
        +handle(C command) void
    }
    class ResultingCommandHandler~C,O~ {
        <<interface>>
        +handle(C command) O
    }
    class Query {
        <<interface>>
    }
    class QueryHandler~Q,R~ {
        <<interface>>
        +handle(Q query) R
    }
    class Paginator~T~ {
        <<record>>
        +List~T~ items
        +boolean hasNext
    }
    class Pagination {
        <<record>>
    }

    class EmailSender {
        <<interface>>
        +send(Email, EmailContent)
    }
    class EmailTemplateRenderer {
        <<interface>>
        +render(String, Map) String
    }
    class EmailContent {
        <<record>>
        +String subject
        +String html
    }

    CommandHandler ..> Command : C extends Command
    ResultingCommandHandler ..> Command : C extends Command
    QueryHandler ..> Query : Q extends Query
    EmailSender ..> EmailContent
```

- Concrete commands (`AddColumnCommand`, …) implement **`Command`**; queries implement **`Query`**.
- Handlers returning a value (`ColumnId`, `UserReadModel`, …) implement **`ResultingCommandHandler`**;
  void ones implement **`CommandHandler`**. Read handlers implement **`QueryHandler`**.
- **`EmailSender`** / **`EmailTemplateRenderer`** are outgoing ports realized in infrastructure
  (`CommonsEmailSender`, `ThymeleafEmailTemplateRenderer`).

## Domain — value objects & events

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB

    class Email {
        <<value object>>
        +String value
        +fromString(String)$ Email
    }
    class Color {
        <<value object>>
        +String value
        +fromString(String)$ Color
    }
    class Label {
        <<value object>>
        +String value
        +fromString(String)$ Label
    }
    class DomainEvent {
        <<interface>>
    }
    class EventId {
        <<value object>>
    }

    class TaskAssignedEvent {
        <<domain event>>
    }
    class BoardPurchaseConfirmedEvent {
        <<domain event>>
    }

    TaskAssignedEvent ..|> DomainEvent
    BoardPurchaseConfirmedEvent ..|> DomainEvent
```

- `Email`, `Color`, `Label` are shared value objects reused across contexts (immutable, self-validating
  records). Context-specific ids (`BoardId`, `TaskId`, …) are **not** here — each context owns its own,
  built on the `Identifiers` helper.
- **`DomainEvent`** is the marker every event implements; events are relayed through the outbox
  (see `infrastructure/shared/outbox/Outbox.md`).
