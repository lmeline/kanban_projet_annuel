# Retrieve User Boards

Paginated list of the connected user's boards (dashboard), sorted by recent activity.

Read side (CQRS): **no aggregate, no mutation**. The handler delegates to `BoardQueryRepository`
(application port) which returns a paginated **read model** projected from a SQL view.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RetrieveUserBoardsServlet
        class BaseApiServlet
        class RetrieveUserBoardsRequest
    }

    namespace Application {
        class RetrieveUserBoardsQuery
        class RetrieveUserBoardsQueryHandler {
            +handle(RetrieveUserBoardsQuery) Paginator~BoardSummary~
        }
        class QueryHandler~Q,R~ {
            <<interface>>
        }
        class BoardQueryRepository {
            <<interface>>
            +retrieveUserBoards(RetrieveUserBoardsQuery) Paginator~BoardSummary~
        }
        class BoardSummary {
            <<read model>>
        }
    }

    namespace Infrastructure {
        class H2BoardQueryRepository
    }

    RetrieveUserBoardsServlet --|> BaseApiServlet
    RetrieveUserBoardsQueryHandler ..|> QueryHandler
    H2BoardQueryRepository ..|> BoardQueryRepository

    RetrieveUserBoardsServlet --> RetrieveUserBoardsQueryHandler : handler
    RetrieveUserBoardsQueryHandler --> BoardQueryRepository : repository
    BoardQueryRepository ..> BoardSummary : projects

    RetrieveUserBoardsServlet ..> RetrieveUserBoardsRequest : builds
    RetrieveUserBoardsRequest ..> RetrieveUserBoardsQuery : toQuery()
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `QueryParameterException` | invalid pagination parameters | 400 |
| `BoardException.RepositoryFailure` | database / I/O failure | 500 |
