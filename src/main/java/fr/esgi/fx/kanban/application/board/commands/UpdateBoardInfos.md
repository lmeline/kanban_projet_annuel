# Update Board Infos

Renames the board and changes its color. Authorization: **ADMIN** role or above.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class UpdateBoardInfosServlet
        class BaseApiServlet
        class UpdateBoardInfosRequest
    }

    namespace Application {
        class UpdateBoardInfosCommand
        class UpdateBoardInfosCommandHandler {
            +handle(UpdateBoardInfosCommand) void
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
            +rename(BoardTitle)
            +changeColor(Color)
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
    }

    UpdateBoardInfosServlet --|> BaseApiServlet
    UpdateBoardInfosCommand ..|> Command
    UpdateBoardInfosCommandHandler ..|> CommandHandler
    H2BoardRepository ..|> BoardRepository

    UpdateBoardInfosServlet --> UpdateBoardInfosCommandHandler : handler
    UpdateBoardInfosCommandHandler --> BoardRepository : loads & saves

    UpdateBoardInfosServlet ..> UpdateBoardInfosRequest : parses
    UpdateBoardInfosRequest ..> UpdateBoardInfosCommand : toCommand()
    UpdateBoardInfosCommandHandler ..> Board : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `BoardException.NotFound` | target board does not exist | 404 |
| `BoardException.Unauthorized` | role below ADMIN | 403 |
| `BoardException.RepositoryFailure` | database / I/O failure | 500 |
