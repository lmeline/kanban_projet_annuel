# Update Task Type Infos

Updates the label and color of an existing task type. Authorization: **ADMIN**.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class UpdateTaskTypeInfosServlet
        class BaseApiServlet
        class UpdateTaskTypeInfosRequest
    }

    namespace Application {
        class UpdateTaskTypeInfosCommand
        class UpdateTaskTypeInfosCommandHandler {
            +handle(UpdateTaskTypeInfosCommand) void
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
        class Board {
            <<aggregate root>>
            +requireRole(UserId, BoardRole)
            +updateTaskTypeInfos(TaskTypeId, Label, Color)
        }
        class TaskType {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
    }

    UpdateTaskTypeInfosServlet --|> BaseApiServlet
    UpdateTaskTypeInfosCommand ..|> Command
    UpdateTaskTypeInfosCommandHandler ..|> CommandHandler
    H2BoardRepository ..|> BoardRepository

    UpdateTaskTypeInfosServlet --> UpdateTaskTypeInfosCommandHandler : handler
    UpdateTaskTypeInfosCommandHandler --> BoardRepository : loads & saves
    Board *-- TaskType : taskTypes

    UpdateTaskTypeInfosServlet ..> UpdateTaskTypeInfosRequest : parses
    UpdateTaskTypeInfosRequest ..> UpdateTaskTypeInfosCommand : toCommand()
    UpdateTaskTypeInfosCommandHandler ..> Board : orchestrates
```
