# Remove Comment

Removes a comment from a task. The aggregate checks that the comment's author matches.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RemoveCommentServlet
        class BaseApiServlet
        class RemoveCommentRequest
    }

    namespace Application {
        class RemoveCommentCommand
        class RemoveCommentCommandHandler {
            +handle(RemoveCommentCommand) void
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
            +removeComment(CommentId, UserId)
        }
        class Comment {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
    }

    RemoveCommentServlet --|> BaseApiServlet
    RemoveCommentCommand ..|> Command
    RemoveCommentCommandHandler ..|> CommandHandler
    H2TaskRepository ..|> TaskRepository

    RemoveCommentServlet --> RemoveCommentCommandHandler : handler
    RemoveCommentCommandHandler --> TaskRepository : loads & saves
    Task *-- Comment : comments

    RemoveCommentServlet ..> RemoveCommentRequest : parses
    RemoveCommentRequest ..> RemoveCommentCommand : toCommand()
    RemoveCommentCommandHandler ..> Task : orchestrates
```
