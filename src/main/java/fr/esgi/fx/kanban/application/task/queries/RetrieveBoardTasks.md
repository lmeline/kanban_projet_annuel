# Retrieve Board Tasks

Lists a board's tasks (light summaries for the kanban grid). Returns an empty list if the board has no
task (or does not exist).

Read side (CQRS): the handler delegates to `TaskQueryRepository` which returns **read models**
(`TaskSummary`) projected from a SQL view.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RetrieveBoardTasksServlet
        class BaseApiServlet
        class RetrieveBoardTasksRequest
    }

    namespace Application {
        class RetrieveBoardTasksQuery
        class RetrieveBoardTasksQueryHandler {
            +handle(RetrieveBoardTasksQuery) List~TaskSummary~
        }
        class QueryHandler~Q,R~ {
            <<interface>>
        }
        class TaskQueryRepository {
            <<interface>>
            +retrieveBoardTasks(BoardId) List~TaskSummary~
        }
        class TaskSummary {
            <<read model>>
        }
    }

    namespace Infrastructure {
        class H2TaskQueryRepository
    }

    RetrieveBoardTasksServlet --|> BaseApiServlet
    RetrieveBoardTasksQueryHandler ..|> QueryHandler
    H2TaskQueryRepository ..|> TaskQueryRepository

    RetrieveBoardTasksServlet --> RetrieveBoardTasksQueryHandler : handler
    RetrieveBoardTasksQueryHandler --> TaskQueryRepository : repository
    TaskQueryRepository ..> TaskSummary : projects

    RetrieveBoardTasksServlet ..> RetrieveBoardTasksRequest : builds
    RetrieveBoardTasksRequest ..> RetrieveBoardTasksQuery : toQuery()
```

## Error mapping

The servlet does not override `handleException`; errors fall through to the base handler.

| Exception | Raised by | HTTP |
|---|---|---|
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
