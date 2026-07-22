# Retrieve User Tasks

Paginated list of tasks assigned to the connected user (dashboard).

Read side (CQRS): the handler delegates to `TaskQueryRepository`, which returns paginated
**`AssignedTaskSummary`** read models projected from the dedicated `list_user_tasks` view. This is a
**screen-specific projection** distinct from `TaskSummary` (the board kanban grid): the dashboard spans
several boards, so the labels the front cannot resolve locally are resolved server-side — board name,
task type (name + color) and column (name + color).

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RetrieveUserTasksServlet
        class BaseApiServlet
        class RetrieveUserTasksRequest
    }

    namespace Application {
        class RetrieveUserTasksQuery
        class RetrieveUserTasksQueryHandler {
            +handle(RetrieveUserTasksQuery) Paginator~AssignedTaskSummary~
        }
        class QueryHandler~Q,R~ {
            <<interface>>
        }
        class TaskQueryRepository {
            <<interface>>
            +retrieveUserTasks(RetrieveUserTasksQuery) Paginator~AssignedTaskSummary~
        }
        class AssignedTaskSummary {
            <<read model>>
            +boardName
            +taskTypeName
            +taskTypeColor
            +columnName
            +columnColor
        }
    }

    namespace Infrastructure {
        class H2TaskQueryRepository
    }

    RetrieveUserTasksServlet --|> BaseApiServlet
    RetrieveUserTasksQueryHandler ..|> QueryHandler
    H2TaskQueryRepository ..|> TaskQueryRepository

    RetrieveUserTasksServlet --> RetrieveUserTasksQueryHandler : handler
    RetrieveUserTasksQueryHandler --> TaskQueryRepository : repository
    TaskQueryRepository ..> AssignedTaskSummary : projects

    RetrieveUserTasksServlet ..> RetrieveUserTasksRequest : builds
    RetrieveUserTasksRequest ..> RetrieveUserTasksQuery : toQuery()
```

> `list_user_tasks` joins `list_tasks` with `boards`, `task_types` and `columns` to add the display
> labels. `TaskSummary` / `list_tasks` and the board-grid path (`retrieveBoardTasks`) are left untouched.

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `QueryParameterException` | invalid pagination parameters | 400 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
