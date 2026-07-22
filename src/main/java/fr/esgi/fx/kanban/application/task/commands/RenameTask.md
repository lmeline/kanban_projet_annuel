# Rename Task

Renames an existing task. **Cross-context adapter**: `BoardMembershipChecker` (task port) implemented
by `H2BoardRepository` (board infra) — the author must be a board member.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RenameTaskServlet
        class BaseApiServlet
        class RenameTaskRequest
    }

    namespace Application {
        class RenameTaskCommand
        class RenameTaskCommandHandler {
            +handle(RenameTaskCommand) void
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
            +save(Task) void
        }
        class Task {
            <<aggregate root>>
            +rename(TaskTitle)
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
        class H2BoardRepository
    }

    RenameTaskServlet --|> BaseApiServlet
    RenameTaskCommand ..|> Command
    RenameTaskCommandHandler ..|> CommandHandler
    H2TaskRepository ..|> TaskRepository
    H2BoardRepository ..|> BoardMembershipChecker

    RenameTaskServlet --> RenameTaskCommandHandler : handler
    RenameTaskCommandHandler --> TaskRepository : loads & saves
    RenameTaskCommandHandler --> BoardMembershipChecker : membershipChecker

    RenameTaskServlet ..> RenameTaskRequest : parses
    RenameTaskRequest ..> RenameTaskCommand : toCommand()
    RenameTaskCommandHandler ..> Task : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.Unauthorized` | author is not a board member | 403 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
