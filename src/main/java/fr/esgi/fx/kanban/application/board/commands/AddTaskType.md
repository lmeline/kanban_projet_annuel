# Add Task Type

Adds a task type to the board (returns the generated `TaskTypeId`). Authorization: **ADMIN**.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class AddTaskTypeServlet
        class BaseApiServlet
        class AddTaskTypeRequest
    }

    namespace Application {
        class AddTaskTypeCommand
        class AddTaskTypeCommandHandler {
            +handle(AddTaskTypeCommand) TaskTypeId
        }
        class Command {
            <<interface>>
        }
        class ResultingCommandHandler~C,R~ {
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
            +addTaskType(Label, Color) TaskTypeId
        }
        class TaskType {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
    }

    AddTaskTypeServlet --|> BaseApiServlet
    AddTaskTypeCommand ..|> Command
    AddTaskTypeCommandHandler ..|> ResultingCommandHandler
    H2BoardRepository ..|> BoardRepository

    AddTaskTypeServlet --> AddTaskTypeCommandHandler : handler
    AddTaskTypeCommandHandler --> BoardRepository : loads & saves
    Board *-- TaskType : taskTypes

    AddTaskTypeServlet ..> AddTaskTypeRequest : parses
    AddTaskTypeRequest ..> AddTaskTypeCommand : toCommand()
    AddTaskTypeCommandHandler ..> Board : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `BoardException.NotFound` | target board does not exist | 404 |
| `BoardException.Unauthorized` | role below ADMIN | 403 |
| `BoardException.TaskTypeLabelAlreadyTaken` | label already used on the board | 409 |
| `BoardException.TaskTypeColorAlreadyTaken` | color already used on the board | 409 |
| `BoardException.RepositoryFailure` | database / I/O failure | 500 |
