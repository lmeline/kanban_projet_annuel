# Change Task Type

Changes a task's type. **Cross-context adapters**: `BoardMembershipChecker` and `TaskIntegrityChecker`
(task ports) implemented by `H2BoardRepository` (board infra) — the author must be a member, and the new
type must belong to the task's board.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class ChangeTaskTypeServlet
        class BaseApiServlet
        class ChangeTaskTypeRequest
    }

    namespace Application {
        class ChangeTaskTypeCommand
        class ChangeTaskTypeCommandHandler {
            +handle(ChangeTaskTypeCommand) void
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
    }

    namespace Domain {
        class TaskRepository {
            <<interface>>
            +findById(TaskId) Optional~Task~
            +save(Task) void
        }
        class Task {
            <<aggregate root>>
            +changeTaskType(TaskTypeId)
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
        class H2BoardRepository
    }

    ChangeTaskTypeServlet --|> BaseApiServlet
    ChangeTaskTypeCommand ..|> Command
    ChangeTaskTypeCommandHandler ..|> CommandHandler
    H2TaskRepository ..|> TaskRepository
    H2BoardRepository ..|> BoardMembershipChecker
    H2BoardRepository ..|> TaskIntegrityChecker

    ChangeTaskTypeServlet --> ChangeTaskTypeCommandHandler : handler
    ChangeTaskTypeCommandHandler --> TaskRepository : loads & saves
    ChangeTaskTypeCommandHandler --> BoardMembershipChecker : membershipChecker
    ChangeTaskTypeCommandHandler --> TaskIntegrityChecker : integrityChecker

    ChangeTaskTypeServlet ..> ChangeTaskTypeRequest : parses
    ChangeTaskTypeRequest ..> ChangeTaskTypeCommand : toCommand()
    ChangeTaskTypeCommandHandler ..> Task : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.Unauthorized` | author is not a board member | 403 |
| `TaskException.IntegrityViolation` | new type not in the task's board | 422 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
