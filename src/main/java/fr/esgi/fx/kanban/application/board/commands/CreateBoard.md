# Create Board

Creates a board with its default structure. **No servlet**: this use case is triggered by the
**post-payment listener** (`BoardPurchaseConfirmedListener`, `purchase` context). Idempotent on the
supplied `boardId` (safe to replay, which the outbox's at-least-once delivery relies on).

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Application {
        class BoardPurchaseConfirmedListener
        class CreateBoardCommand
        class CreateBoardCommandHandler {
            +handle(CreateBoardCommand) BoardId
        }
        class Command {
            <<interface>>
        }
        class ResultingCommandHandler~C,R~ {
            <<interface>>
        }
    }

    namespace Domain {
        class BoardRepository {
            <<interface>>
            +findById(BoardId) Optional~Board~
            +create(Board) void
        }
        class Board {
            <<aggregate root>>
            +create(BoardId, BoardTitle, Color, UserId)$ Board
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
    }

    CreateBoardCommand ..|> Command
    CreateBoardCommandHandler ..|> ResultingCommandHandler
    H2BoardRepository ..|> BoardRepository

    BoardPurchaseConfirmedListener --> CreateBoardCommandHandler : handler
    CreateBoardCommandHandler --> BoardRepository : loads & saves

    BoardPurchaseConfirmedListener ..> CreateBoardCommand : builds
    CreateBoardCommandHandler ..> Board : orchestrates
```

## Error handling

No HTTP contract: this use case is invoked by the outbox listener, not by a servlet. A
`BoardException.RepositoryFailure` (or any failure) is surfaced to the outbox worker, which retries and
eventually dead-letters the event. Creation is idempotent, so a retry after a partial success is safe.
