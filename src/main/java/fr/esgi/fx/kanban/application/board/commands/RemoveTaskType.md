# Remove Task Type

Removes a task type. **Cross-context adapter**: `TaskDependenciesChecker` (board port) implemented by
`H2TaskRepository` (task infra) — checks that no task uses this type before deletion. The aggregate
protects the "at least one task type" invariant.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RemoveTaskTypeServlet
        class BaseApiServlet
        class RemoveTaskTypeRequest
    }

    namespace Application {
        class RemoveTaskTypeCommand
        class RemoveTaskTypeCommandHandler {
            +handle(RemoveTaskTypeCommand) void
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
            +taskTypeHasDependencies(TaskTypeId) boolean
        }
        class Board {
            <<aggregate root>>
            +requireRole(UserId, BoardRole)
            +findTaskTypeById(TaskTypeId) TaskType
            +removeTaskType(TaskTypeId)
        }
        class TaskType {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
        class H2TaskRepository
    }

    RemoveTaskTypeServlet --|> BaseApiServlet
    RemoveTaskTypeCommand ..|> Command
    RemoveTaskTypeCommandHandler ..|> CommandHandler
    H2BoardRepository ..|> BoardRepository
    H2TaskRepository ..|> TaskDependenciesChecker

    RemoveTaskTypeServlet --> RemoveTaskTypeCommandHandler : handler
    RemoveTaskTypeCommandHandler --> BoardRepository : loads & saves
    RemoveTaskTypeCommandHandler --> TaskDependenciesChecker : taskDependenciesChecker
    Board *-- TaskType : taskTypes

    RemoveTaskTypeServlet ..> RemoveTaskTypeRequest : parses
    RemoveTaskTypeRequest ..> RemoveTaskTypeCommand : toCommand()
    RemoveTaskTypeCommandHandler ..> Board : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `BoardException.NotFound` | target board does not exist | 404 |
| `BoardException.Unauthorized` | role below ADMIN | 403 |
| `BoardException.TaskTypeNotFound` | task type not found | 404 |
| `BoardException.TaskTypeHasDependencies` | tasks still use the type | 409 |
| `BoardException.LastTaskTypeProtected` | cannot remove the board's last type | 422 |
| `BoardException.RepositoryFailure` | database / I/O failure | 500 |
