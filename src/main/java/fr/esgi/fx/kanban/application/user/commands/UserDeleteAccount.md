# User Delete Account

Deletes the connected user's account. The servlet builds the command from the session (no `*Request`).

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class UserDeleteAccountServlet
        class BaseApiServlet
    }

    namespace Application {
        class UserDeleteAccountCommand
        class UserDeleteAccountCommandHandler {
            +handle(UserDeleteAccountCommand) void
        }
        class Command {
            <<interface>>
        }
        class CommandHandler~C~ {
            <<interface>>
        }
    }

    namespace Domain {
        class UserRepository {
            <<interface>>
            +findById(UserId) Optional~User~
            +delete(UserId) void
        }
        class User {
            <<aggregate root>>
        }
    }

    namespace Infrastructure {
        class H2UserRepository
    }

    UserDeleteAccountServlet --|> BaseApiServlet
    UserDeleteAccountCommand ..|> Command
    UserDeleteAccountCommandHandler ..|> CommandHandler
    H2UserRepository ..|> UserRepository

    UserDeleteAccountServlet --> UserDeleteAccountCommandHandler : handler
    UserDeleteAccountCommandHandler --> UserRepository : loads & deletes

    UserDeleteAccountServlet ..> UserDeleteAccountCommand : builds
    UserDeleteAccountCommandHandler ..> User : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `UserException.NotFound` | user not found | 404 |
| `UserException.RepositoryFailure` | database / I/O failure | 500 |
