# Search Users

Searches users (e.g. to invite a member to a board).

Read side (CQRS): the handler delegates to `UserQueryRepository` which returns a list of **read models**
projected from a SQL view.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class SearchUsersServlet
        class BaseApiServlet
        class SearchUsersRequest
    }

    namespace Application {
        class SearchUsersQuery
        class SearchUsersQueryHandler {
            +handle(SearchUsersQuery) List~UserReadModel~
        }
        class QueryHandler~Q,R~ {
            <<interface>>
        }
        class UserQueryRepository {
            <<interface>>
            +searchUsers(SearchUsersQuery) List~UserReadModel~
        }
        class UserReadModel {
            <<read model>>
        }
    }

    namespace Infrastructure {
        class H2UserQueryRepository
    }

    SearchUsersServlet --|> BaseApiServlet
    SearchUsersQueryHandler ..|> QueryHandler
    H2UserQueryRepository ..|> UserQueryRepository

    SearchUsersServlet --> SearchUsersQueryHandler : handler
    SearchUsersQueryHandler --> UserQueryRepository : repository
    UserQueryRepository ..> UserReadModel : projects

    SearchUsersServlet ..> SearchUsersRequest : builds
    SearchUsersRequest ..> SearchUsersQuery : toQuery()
```

## Error mapping

The servlet does not override `handleException`; errors fall through to the base handler.

| Exception | Raised by | HTTP |
|---|---|---|
| `UserException.RepositoryFailure` | database / I/O failure | 500 |
