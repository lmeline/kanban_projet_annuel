# Retrieve Board

Loads the full detail of a board (columns, types, members) to render the board page. The servlet builds
the query **directly** from the path identifier (no `*Request`).

Read side (CQRS): **no aggregate, no mutation**. The handler delegates to `BoardQueryRepository`
(application port) which returns a **read model** projected from a SQL view.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RetrieveBoardServlet
        class BaseApiServlet
    }

    namespace Application {
        class RetrieveBoardQuery
        class RetrieveBoardQueryHandler {
            +handle(RetrieveBoardQuery) BoardReadModel
        }
        class QueryHandler~Q,R~ {
            <<interface>>
        }
        class BoardQueryRepository {
            <<interface>>
            +retrieveBoardById(BoardId) Optional~BoardReadModel~
        }
        class BoardReadModel {
            <<read model>>
        }
    }

    namespace Infrastructure {
        class H2BoardQueryRepository
    }

    RetrieveBoardServlet --|> BaseApiServlet
    RetrieveBoardQueryHandler ..|> QueryHandler
    H2BoardQueryRepository ..|> BoardQueryRepository

    RetrieveBoardServlet --> RetrieveBoardQueryHandler : handler
    RetrieveBoardQueryHandler --> BoardQueryRepository : repository
    BoardQueryRepository ..> BoardReadModel : projects

    RetrieveBoardServlet ..> RetrieveBoardQuery : builds
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid path | 404 |
| `IdentifierException` | malformed board id | 404 |
| `BoardException.NotFound` | board not found | 404 |
| `BoardException.RepositoryFailure` | database / I/O failure | 500 |
