# Retrieve Task

Loads the full detail of a task (description, comments, attachments, transitions) when opening a card.
The servlet builds the query from the path identifier (no `*Request`).

Read side (CQRS): the handler delegates to `TaskQueryRepository` which returns a **read model** projected
from a SQL view.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RetrieveTaskServlet
        class BaseApiServlet
    }

    namespace Application {
        class RetrieveTaskQuery
        class RetrieveTaskQueryHandler {
            +handle(RetrieveTaskQuery) TaskReadModel
        }
        class QueryHandler~Q,R~ {
            <<interface>>
        }
        class TaskQueryRepository {
            <<interface>>
            +retrieveTask(TaskId) Optional~TaskReadModel~
        }
        class TaskReadModel {
            <<read model>>
        }
    }

    namespace Infrastructure {
        class H2TaskQueryRepository
    }

    RetrieveTaskServlet --|> BaseApiServlet
    RetrieveTaskQueryHandler ..|> QueryHandler
    H2TaskQueryRepository ..|> TaskQueryRepository

    RetrieveTaskServlet --> RetrieveTaskQueryHandler : handler
    RetrieveTaskQueryHandler --> TaskQueryRepository : repository
    TaskQueryRepository ..> TaskReadModel : projects

    RetrieveTaskServlet ..> RetrieveTaskQuery : builds
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `IdentifierException` | malformed task id | 404 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
