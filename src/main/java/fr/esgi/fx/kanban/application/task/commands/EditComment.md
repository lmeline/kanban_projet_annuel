# Edit Comment

Edits an existing comment. The aggregate checks that the comment's author matches.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class EditCommentServlet
        class BaseApiServlet
        class EditCommentRequest
    }

    namespace Application {
        class EditCommentCommand
        class EditCommentCommandHandler {
            +handle(EditCommentCommand) void
        }
        class Command {
            <<interface>>
        }
        class CommandHandler~C~ {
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
            +updateComment(CommentId, UserId, CommentContent)
        }
        class Comment {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
    }

    EditCommentServlet --|> BaseApiServlet
    EditCommentCommand ..|> Command
    EditCommentCommandHandler ..|> CommandHandler
    H2TaskRepository ..|> TaskRepository

    EditCommentServlet --> EditCommentCommandHandler : handler
    EditCommentCommandHandler --> TaskRepository : loads & saves
    Task *-- Comment : comments

    EditCommentServlet ..> EditCommentRequest : parses
    EditCommentRequest ..> EditCommentCommand : toCommand()
    EditCommentCommandHandler ..> Task : orchestrates
```
