# Board Purchase Confirmed (listener)

Consumes the `BoardPurchaseConfirmedEvent` (dispatched by the outbox after payment) and materializes the
board by delegating to the **board-context use case** `CreateBoard`, with the `boardId` pre-generated at
initiation. The outbox's at-least-once delivery is safe thanks to `CreateBoard`'s idempotency.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Domain {
        class BoardPurchaseConfirmedEvent {
            <<domain event>>
        }
    }

    namespace Application {
        class BoardPurchaseConfirmedListener {
            +handle(BoardPurchaseConfirmedEvent)
        }
        class CreateBoardCommand
        class CreateBoardCommandHandler {
            +handle(CreateBoardCommand) BoardId
        }
    }

    BoardPurchaseConfirmedListener --> CreateBoardCommandHandler : createBoardCommandHandler

    BoardPurchaseConfirmedListener ..> BoardPurchaseConfirmedEvent : reacts to
    BoardPurchaseConfirmedListener ..> CreateBoardCommand : builds
```

## Error handling

No HTTP contract: this listener runs in the outbox worker and delegates to `CreateBoard`. A failure is
retried by the worker and eventually dead-lettered; `CreateBoard` being idempotent, a retry after a
partial success does not create a duplicate board.
