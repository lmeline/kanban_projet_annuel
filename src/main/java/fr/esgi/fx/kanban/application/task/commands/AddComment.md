# Add Comment

Adds a comment to a task (returns the generated `CommentId`). No cross-context check: access control
relies on membership already established at the presentation layer.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class AddCommentServlet
        class BaseApiServlet
        class AddCommentRequest
    }

    namespace Application {
        class AddCommentCommand
        class AddCommentCommandHandler {
            +handle(AddCommentCommand) CommentId
        }
        class Command {
            <<interface>>
        }
        class ResultingCommandHandler~C,R~ {
            <<interface>>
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
            +addComment(UserId, CommentContent) CommentId
        }
        class Comment {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
    }

    AddCommentServlet --|> BaseApiServlet
    AddCommentCommand ..|> Command
    AddCommentCommandHandler ..|> ResultingCommandHandler
    H2TaskRepository ..|> TaskRepository

    AddCommentServlet --> AddCommentCommandHandler : handler
    AddCommentCommandHandler --> TaskRepository : loads & saves
    Task *-- Comment : comments

    AddCommentServlet ..> AddCommentRequest : parses
    AddCommentRequest ..> AddCommentCommand : toCommand()
    AddCommentCommandHandler ..> Task : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
