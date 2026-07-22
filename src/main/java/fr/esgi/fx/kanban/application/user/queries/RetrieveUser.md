# Retrieve User

Loads a user's profile (info page). The entry point is `UserInfosPageServlet`, which builds the query.

Read side (CQRS): the handler delegates to `UserQueryRepository` which returns a **read model** projected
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
        class UserInfosPageServlet
        class BaseApiServlet
    }

    namespace Application {
        class RetrieveUserQuery
        class RetrieveUserQueryHandler {
            +handle(RetrieveUserQuery) UserReadModel
        }
        class QueryHandler~Q,R~ {
            <<interface>>
        }
        class UserQueryRepository {
            <<interface>>
            +retrieveUser(UserId) Optional~UserReadModel~
        }
        class UserReadModel {
            <<read model>>
        }
    }

    namespace Infrastructure {
        class H2UserQueryRepository
    }

    UserInfosPageServlet --|> BaseApiServlet
    RetrieveUserQueryHandler ..|> QueryHandler
    H2UserQueryRepository ..|> UserQueryRepository

    UserInfosPageServlet --> RetrieveUserQueryHandler : handler
    RetrieveUserQueryHandler --> UserQueryRepository : repository
    UserQueryRepository ..> UserReadModel : projects

    UserInfosPageServlet ..> RetrieveUserQuery : builds
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `UserException.NotFound` | user not found | 404 |
| `UserException.RepositoryFailure` | database / I/O failure | 500 |
