# Retrieve User Tasks

Paginated list of tasks assigned to the connected user (dashboard).

Read side (CQRS): the handler delegates to `TaskQueryRepository` which returns paginated **read models**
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
        class RetrieveUserTasksServlet
        class BaseApiServlet
        class RetrieveUserTasksRequest
    }

    namespace Application {
        class RetrieveUserTasksQuery
        class RetrieveUserTasksQueryHandler {
            +handle(RetrieveUserTasksQuery) Paginator~TaskSummary~
        }
        class QueryHandler~Q,R~ {
            <<interface>>
        }
        class TaskQueryRepository {
            <<interface>>
            +retrieveUserTasks(RetrieveUserTasksQuery) Paginator~TaskSummary~
        }
        class TaskSummary {
            <<read model>>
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
    TaskQueryRepository ..> TaskSummary : projects

    RetrieveUserTasksServlet ..> RetrieveUserTasksRequest : builds
    RetrieveUserTasksRequest ..> RetrieveUserTasksQuery : toQuery()
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `QueryParameterException` | invalid pagination parameters | 400 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
