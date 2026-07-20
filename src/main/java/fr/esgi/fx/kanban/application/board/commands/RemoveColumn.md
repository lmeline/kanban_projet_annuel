# Remove Column

Removes a column. **Cross-context adapter**: `TaskDependenciesChecker` (board domain port) is
implemented by `H2TaskRepository` (infra of the **task** context) — the board checks that no task
depends on the column before deletion. The aggregate also protects the "at least one column" invariant.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RemoveColumnServlet
        class BaseApiServlet
        class RemoveColumnRequest
    }

    namespace Application {
        class RemoveColumnCommand
        class RemoveColumnCommandHandler {
            +handle(RemoveColumnCommand) void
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
        class TaskDependenciesChecker {
            <<interface>>
            +columnHasDependencies(ColumnId) boolean
        }
        class Board {
            <<aggregate root>>
            +requireRole(UserId, BoardRole)
            +findColumnById(ColumnId) Column
            +removeColumn(ColumnId)
        }
        class Column {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
        class H2TaskRepository
    }

    RemoveColumnServlet --|> BaseApiServlet
    RemoveColumnCommand ..|> Command
    RemoveColumnCommandHandler ..|> CommandHandler
    H2BoardRepository ..|> BoardRepository
    H2TaskRepository ..|> TaskDependenciesChecker

    RemoveColumnServlet --> RemoveColumnCommandHandler : handler
    RemoveColumnCommandHandler --> BoardRepository : loads & saves
    RemoveColumnCommandHandler --> TaskDependenciesChecker : taskDependenciesChecker
    Board *-- Column : columns

    RemoveColumnServlet ..> RemoveColumnRequest : parses
    RemoveColumnRequest ..> RemoveColumnCommand : toCommand()
    RemoveColumnCommandHandler ..> Board : orchestrates
```
