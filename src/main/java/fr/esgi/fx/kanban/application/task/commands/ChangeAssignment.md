# Change Assignment

Assigns / unassigns a task. **Cross-context adapter**: `BoardMembershipChecker` (task port) implemented
by `H2BoardRepository` (board infra) — both the author **and** the new assignee must be board members.

When the assignee actually changes, `Task.assignUser()` emits a `TaskAssignedEvent`. On save,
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
        class ChangeAssignmentServlet
        class BaseApiServlet
        class ChangeAssignmentRequest
    }

    namespace Application {
        class ChangeAssignmentCommand
        class ChangeAssignmentCommandHandler {
            +handle(ChangeAssignmentCommand) void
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
            +assignUser(UserId)
            +unassignUser()
        }
        class TaskAssignedEvent {
            <<domain event>>
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
        class H2BoardRepository
    }

    ChangeAssignmentServlet --|> BaseApiServlet
    ChangeAssignmentCommand ..|> Command
    ChangeAssignmentCommandHandler ..|> CommandHandler
    H2TaskRepository ..|> TaskRepository
    H2BoardRepository ..|> BoardMembershipChecker

    ChangeAssignmentServlet --> ChangeAssignmentCommandHandler : handler
    ChangeAssignmentCommandHandler --> TaskRepository : loads & saves
    ChangeAssignmentCommandHandler --> BoardMembershipChecker : membershipChecker

    ChangeAssignmentServlet ..> ChangeAssignmentRequest : parses
    ChangeAssignmentRequest ..> ChangeAssignmentCommand : toCommand()
    ChangeAssignmentCommandHandler ..> Task : orchestrates
    Task ..> TaskAssignedEvent : emits (assignUser)
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.Unauthorized` | author is not a board member | 403 |
| `TaskException.InvalidUser` | assignee is not a board member | 422 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
