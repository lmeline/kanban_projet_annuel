# Change Priority

Changes a task's priority. **Cross-context adapter**: `BoardMembershipChecker` (task port) implemented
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
        class ChangePriorityServlet
        class BaseApiServlet
        class ChangePriorityRequest
    }

    namespace Application {
        class ChangePriorityCommand
        class ChangePriorityCommandHandler {
            +handle(ChangePriorityCommand) void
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
            +changePriority(Priority)
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
        class H2BoardRepository
    }

    ChangePriorityServlet --|> BaseApiServlet
    ChangePriorityCommand ..|> Command
    ChangePriorityCommandHandler ..|> CommandHandler
    H2TaskRepository ..|> TaskRepository
    H2BoardRepository ..|> BoardMembershipChecker

    ChangePriorityServlet --> ChangePriorityCommandHandler : handler
    ChangePriorityCommandHandler --> TaskRepository : loads & saves
    ChangePriorityCommandHandler --> BoardMembershipChecker : membershipChecker

    ChangePriorityServlet ..> ChangePriorityRequest : parses
    ChangePriorityRequest ..> ChangePriorityCommand : toCommand()
    ChangePriorityCommandHandler ..> Task : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.Unauthorized` | author is not a board member | 403 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
