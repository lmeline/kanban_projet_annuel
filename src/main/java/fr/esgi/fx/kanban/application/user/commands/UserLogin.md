# User Login

Authenticates a user: fetches the account by username, then verifies the password via `PasswordHasher`.
Returns a `UserReadModel` (session identity). Deliberately does not distinguish "unknown account" from
"wrong password" in the message.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class UserLoginServlet
        class BaseApiServlet
        class UserLoginRequest
    }

    namespace Application {
        class UserLoginCommand
        class UserLoginCommandHandler {
            +handle(UserLoginCommand) UserReadModel
        }
        class Command {
            <<interface>>
        }
        class ResultingCommandHandler~C,R~ {
            <<interface>>
        }
    }

    namespace Domain {
        class UserRepository {
            <<interface>>
            +findByUsername(Username) Optional~User~
        }
        class PasswordHasher {
            <<interface>>
            +matches(String, HashedPassword) boolean
        }
        class User {
            <<aggregate root>>
        }
    }

    namespace Infrastructure {
        class H2UserRepository
        class BcryptPasswordHasher
    }

    UserLoginServlet --|> BaseApiServlet
    UserLoginCommand ..|> Command
    UserLoginCommandHandler ..|> ResultingCommandHandler
    H2UserRepository ..|> UserRepository
    BcryptPasswordHasher ..|> PasswordHasher

    UserLoginServlet --> UserLoginCommandHandler : handler
    UserLoginCommandHandler --> UserRepository : fetches
    UserLoginCommandHandler --> PasswordHasher : passwordHasher

    UserLoginServlet ..> UserLoginRequest : parses
    UserLoginRequest ..> UserLoginCommand : toCommand()
    UserLoginCommandHandler ..> User : verifies
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `UserException.NotFound` | unknown username | 404 |
| `UserException.InvalidCredentials` | wrong password | 403 |
| `UserException.RepositoryFailure` | database / I/O failure | 500 |

> Note: unknown username (404) and wrong password (403) return **different** status codes — an account
> enumeration vector flagged in the backend review.
