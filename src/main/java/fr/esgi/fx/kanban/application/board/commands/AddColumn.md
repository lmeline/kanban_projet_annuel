# Add Column

Adds a column to the board (returns the domain-generated `ColumnId`). Authorization: **ADMIN**.

> This use case is documented **exhaustively**, exceptions included, as the reference example for the
> error-handling pattern: errors are raised at every boundary (validation in presentation, existence in
> application, invariants in domain, I/O in infrastructure) and all converge to the servlet's
> `handleException`, which maps them to HTTP status codes. The other use case diagrams keep only the
> happy path to stay readable.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class AddColumnServlet
        class BaseApiServlet
        class AddColumnRequest
        class RequestValidationException {
            <<exception>>
        }
    }

    namespace Application {
        class AddColumnCommand
        class AddColumnCommandHandler {
            +handle(AddColumnCommand) ColumnId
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
            +save(Board) void
        }
        class Board {
            <<aggregate root>>
            +requireRole(UserId, BoardRole)
            +addColumn(Label, Color) ColumnId
        }
        class Column {
            <<entity>>
        }
        class BoardException {
            <<exception>>
        }
        class NotFound {
            <<exception>>
        }
        class Unauthorized {
            <<exception>>
        }
        class MaxColumnReached {
            <<exception>>
        }
        class ColumnLabelAlreadyTaken {
            <<exception>>
        }
        class ColumnColorAlreadyTaken {
            <<exception>>
        }
        class RepositoryFailure {
            <<exception>>
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
    }

    %% structure (happy path)
    AddColumnServlet --|> BaseApiServlet
    AddColumnCommand ..|> Command
    AddColumnCommandHandler ..|> ResultingCommandHandler
    H2BoardRepository ..|> BoardRepository
    AddColumnServlet --> AddColumnCommandHandler : handler
    AddColumnCommandHandler --> BoardRepository : loads & saves
    Board *-- Column : columns
    AddColumnServlet ..> AddColumnRequest : parses
    AddColumnRequest ..> AddColumnCommand : toCommand()
    AddColumnCommandHandler ..> Board : orchestrates

    %% exception taxonomy
    NotFound --|> BoardException
    Unauthorized --|> BoardException
    MaxColumnReached --|> BoardException
    ColumnLabelAlreadyTaken --|> BoardException
    ColumnColorAlreadyTaken --|> BoardException
    RepositoryFailure --|> BoardException

    %% who throws what (error paths)
    AddColumnServlet ..> RequestValidationException : throws
    AddColumnCommandHandler ..> NotFound : throws
    Board ..> Unauthorized : throws
    Board ..> MaxColumnReached : throws
    Board ..> ColumnLabelAlreadyTaken : throws
    Board ..> ColumnColorAlreadyTaken : throws
    H2BoardRepository ..> RepositoryFailure : throws
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | `AddColumnServlet` (invalid request body) | 400 |
| `BoardException.NotFound` | `AddColumnCommandHandler` (target board does not exist) | 404 |
| `BoardException.Unauthorized` | `Board.requireRole` (role below ADMIN) | 403 |
| `BoardException.MaxColumnReached` | `Board.addColumn` (column limit reached) | 409 |
| `BoardException.ColumnLabelAlreadyTaken` | `Board.addColumn` (label taken on the board) | 409 |
| `BoardException.ColumnColorAlreadyTaken` | `Board.addColumn` (color taken on the board) | 409 |
| `BoardException.RepositoryFailure` | `H2BoardRepository` (wraps `DatabaseException`) | 500 |

> The value-object exceptions (`LabelException`, `ColorException`, `IdentifierException`) do not appear:
> they are caught inside `AddColumnRequest.validate()` and folded into `RequestValidationException`.
