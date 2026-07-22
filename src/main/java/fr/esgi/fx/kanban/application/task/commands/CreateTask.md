# Create Task

Creates a task in a column (returns the generated `TaskId`). **Cross-context adapters**:
`BoardMembershipChecker` and `TaskIntegrityChecker` (task application ports) implemented by
`H2BoardRepository` (**board** infra) — check that the author is a board member and that the
column + task type actually belong to that board.

If the task is created **already assigned**, `Task.assignUser()` emits a `TaskAssignedEvent`. On save,
`H2TaskRepository` drains `task.pullEvents()` to the **outbox** (same transaction); the dispatcher then
delivers it to the [`TaskAssignedListener`](../listeners/TaskAssigned.md) which notifies the assignee by
email.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class CreateTaskServlet
        class BaseApiServlet
        class CreateTaskRequest
    }

    namespace Application {
        class CreateTaskCommand
        class CreateTaskCommandHandler {
            +handle(CreateTaskCommand) TaskId
        }
        class Command {
            <<interface>>
        }
        class ResultingCommandHandler~C,R~ {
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
            +save(Task) void
        }
        class Task {
            <<aggregate root>>
            +create(...)$ Task
            +assignUser(UserId)
        }
        class TaskAssignedEvent {
            <<domain event>>
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
        class H2BoardRepository
    }

    CreateTaskServlet --|> BaseApiServlet
    CreateTaskCommand ..|> Command
    CreateTaskCommandHandler ..|> ResultingCommandHandler
    H2TaskRepository ..|> TaskRepository
    H2BoardRepository ..|> BoardMembershipChecker
    H2BoardRepository ..|> TaskIntegrityChecker

    CreateTaskServlet --> CreateTaskCommandHandler : handler
    CreateTaskCommandHandler --> TaskRepository : saves
    CreateTaskCommandHandler --> BoardMembershipChecker : membershipChecker
    CreateTaskCommandHandler --> TaskIntegrityChecker : integrityChecker

    CreateTaskServlet ..> CreateTaskRequest : parses
    CreateTaskRequest ..> CreateTaskCommand : toCommand()
    CreateTaskCommandHandler ..> Task : orchestrates
    Task ..> TaskAssignedEvent : emits (if assigned)
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `TaskException.Unauthorized` | author is not a board member | 403 |
| `TaskException.IntegrityViolation` | column or type not in the board | 422 |
| `TaskException.InvalidUser` | assignee is not a board member | 422 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
