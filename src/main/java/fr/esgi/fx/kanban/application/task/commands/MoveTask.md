# Move Task

Moves a task (column / position). **Cross-context adapters**: `BoardMembershipChecker` and
`TaskIntegrityChecker` implemented by `H2BoardRepository` (board infra). When the column changes, a
transition is recorded via `TaskMovementRecorder` (implemented by `H2TaskRepository`) — the save and the
history record are **not** in the same transaction.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class MoveTaskServlet
        class BaseApiServlet
        class MoveTaskRequest
    }

    namespace Application {
        class MoveTaskCommand
        class MoveTaskCommandHandler {
            +handle(MoveTaskCommand) void
        }
        class Command {
            <<interface>>
        }
        class CommandHandler~C~ {
            <<interface>>
        }
        class BoardMembershipChecker {
            <<interface>>
            +isMember(UserId, BoardId) boolean
        }
        class TaskIntegrityChecker {
            <<interface>>
            +hasValidIntegrity(BoardId, ColumnId, TaskTypeId) boolean
        }
        class TaskMovementRecorder {
            <<interface>>
            +record(TaskId, ColumnId, ColumnId, UserId)
        }
    }

    namespace Domain {
        class TaskRepository {
            <<interface>>
            +findById(TaskId) Optional~Task~
            +save(Task) void
        }
        class Task {
            <<aggregate root>>
            +moveTo(ColumnId, Position)
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
        class H2BoardRepository
    }

    MoveTaskServlet --|> BaseApiServlet
    MoveTaskCommand ..|> Command
    MoveTaskCommandHandler ..|> CommandHandler
    H2TaskRepository ..|> TaskRepository
    H2TaskRepository ..|> TaskMovementRecorder
    H2BoardRepository ..|> BoardMembershipChecker
    H2BoardRepository ..|> TaskIntegrityChecker

    MoveTaskServlet --> MoveTaskCommandHandler : handler
    MoveTaskCommandHandler --> TaskRepository : loads & saves
    MoveTaskCommandHandler --> BoardMembershipChecker : membershipChecker
    MoveTaskCommandHandler --> TaskIntegrityChecker : integrityChecker
    MoveTaskCommandHandler --> TaskMovementRecorder : movementRecorder

    MoveTaskServlet ..> MoveTaskRequest : parses
    MoveTaskRequest ..> MoveTaskCommand : toCommand()
    MoveTaskCommandHandler ..> Task : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.Unauthorized` | author is not a board member | 403 |
| `TaskException.IntegrityViolation` | target column not in the board | 422 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
