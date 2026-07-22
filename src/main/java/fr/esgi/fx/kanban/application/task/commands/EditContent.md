# Edit Content

Edits (or clears) a task's description. **Cross-context adapter**: `BoardMembershipChecker` (task port)
implemented by `H2BoardRepository` (board infra) — the author must be a board member.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class EditContentServlet
        class BaseApiServlet
        class EditContentRequest
    }

    namespace Application {
        class EditContentCommand
        class EditContentCommandHandler {
            +handle(EditContentCommand) void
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
            +editContent(Content)
            +clearContent()
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
        class H2BoardRepository
    }

    EditContentServlet --|> BaseApiServlet
    EditContentCommand ..|> Command
    EditContentCommandHandler ..|> CommandHandler
    H2TaskRepository ..|> TaskRepository
    H2BoardRepository ..|> BoardMembershipChecker

    EditContentServlet --> EditContentCommandHandler : handler
    EditContentCommandHandler --> TaskRepository : loads & saves
    EditContentCommandHandler --> BoardMembershipChecker : membershipChecker

    EditContentServlet ..> EditContentRequest : parses
    EditContentRequest ..> EditContentCommand : toCommand()
    EditContentCommandHandler ..> Task : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.Unauthorized` | author is not a board member | 403 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
