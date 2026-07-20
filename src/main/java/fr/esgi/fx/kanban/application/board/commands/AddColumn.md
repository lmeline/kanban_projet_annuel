# Add Column

Adds a column to the board (returns the domain-generated `ColumnId`). Authorization: **ADMIN**.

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
    }

    namespace Infrastructure {
        class H2BoardRepository
    }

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
```
