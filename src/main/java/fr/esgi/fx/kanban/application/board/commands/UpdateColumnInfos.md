# Update Column Infos

Updates the label and color of an existing column (atomic operation). Authorization: **ADMIN**.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class UpdateColumnInfosServlet
        class BaseApiServlet
        class UpdateColumnInfosRequest
    }

    namespace Application {
        class UpdateColumnInfosCommand
        class UpdateColumnInfosCommandHandler {
            +handle(UpdateColumnInfosCommand) void
        }
        class Command {
            <<interface>>
        }
        class CommandHandler~C~ {
            <<interface>>
        }
    }

    namespace Domain {
        class BoardRepository {
            <<interface>>
            +findById(BoardId) Optional~Board~
            +save(Board) void
        }
        class Board {
            <<aggregate root>>
            +requireRole(UserId, BoardRole)
            +updateColumnInfos(ColumnId, Label, Color)
        }
        class Column {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
    }

    UpdateColumnInfosServlet --|> BaseApiServlet
    UpdateColumnInfosCommand ..|> Command
    UpdateColumnInfosCommandHandler ..|> CommandHandler
    H2BoardRepository ..|> BoardRepository

    UpdateColumnInfosServlet --> UpdateColumnInfosCommandHandler : handler
    UpdateColumnInfosCommandHandler --> BoardRepository : loads & saves
    Board *-- Column : columns

    UpdateColumnInfosServlet ..> UpdateColumnInfosRequest : parses
    UpdateColumnInfosRequest ..> UpdateColumnInfosCommand : toCommand()
    UpdateColumnInfosCommandHandler ..> Board : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `BoardException.NotFound` | target board does not exist | 404 |
| `BoardException.ColumnNotFound` | column not found | 404 |
| `BoardException.ColumnLabelAlreadyTaken` | label already used on the board | 409 |
| `BoardException.ColumnColorAlreadyTaken` | color already used on the board | 409 |
| `BoardException.Unauthorized` | role below ADMIN | 403 |
| `BoardException.RepositoryFailure` | database / I/O failure | 500 |
