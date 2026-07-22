# Rearrange Columns

Reorders the board's columns from an ordered list of identifiers. Authorization: **ADMIN**.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RearrangeColumnsServlet
        class BaseApiServlet
        class RearrangeColumnsRequest
    }

    namespace Application {
        class RearrangeColumnsCommand
        class RearrangeColumnsCommandHandler {
            +handle(RearrangeColumnsCommand) void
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
            +rearrangeColumns(List~ColumnId~)
        }
        class Column {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
    }

    RearrangeColumnsServlet --|> BaseApiServlet
    RearrangeColumnsCommand ..|> Command
    RearrangeColumnsCommandHandler ..|> CommandHandler
    H2BoardRepository ..|> BoardRepository

    RearrangeColumnsServlet --> RearrangeColumnsCommandHandler : handler
    RearrangeColumnsCommandHandler --> BoardRepository : loads & saves
    Board *-- Column : columns

    RearrangeColumnsServlet ..> RearrangeColumnsRequest : parses
    RearrangeColumnsRequest ..> RearrangeColumnsCommand : toCommand()
    RearrangeColumnsCommandHandler ..> Board : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `BoardException.NotFound` | target board does not exist | 404 |
| `BoardException.Unauthorized` | role below ADMIN | 403 |
| `BoardException.ColumnReorderMismatch` | ordered ids don't match the board's columns | 422 |
| `BoardException.RepositoryFailure` | database / I/O failure | 500 |
