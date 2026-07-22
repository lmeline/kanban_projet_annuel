# Delete Task

Deletes a task. **Cross-context adapter**: `BoardMembershipChecker` (task port) implemented by
`H2BoardRepository` (board infra) — the author must be a member of the task's board.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class DeleteTaskServlet
        class BaseApiServlet
        class DeleteTaskRequest
    }

    namespace Application {
        class DeleteTaskCommand
        class DeleteTaskCommandHandler {
            +handle(DeleteTaskCommand) void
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
    }

    namespace Domain {
        class TaskRepository {
            <<interface>>
            +findById(TaskId) Optional~Task~
            +delete(TaskId) void
        }
        class Task {
            <<aggregate root>>
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
        class H2BoardRepository
    }

    DeleteTaskServlet --|> BaseApiServlet
    DeleteTaskCommand ..|> Command
    DeleteTaskCommandHandler ..|> CommandHandler
    H2TaskRepository ..|> TaskRepository
    H2BoardRepository ..|> BoardMembershipChecker

    DeleteTaskServlet --> DeleteTaskCommandHandler : handler
    DeleteTaskCommandHandler --> TaskRepository : loads & deletes
    DeleteTaskCommandHandler --> BoardMembershipChecker : membershipChecker

    DeleteTaskServlet ..> DeleteTaskRequest : parses
    DeleteTaskRequest ..> DeleteTaskCommand : toCommand()
    DeleteTaskCommandHandler ..> Task : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.Unauthorized` | author is not a board member | 403 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
