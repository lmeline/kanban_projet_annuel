# User Update Infos

Updates username and/or email (uniqueness checked for each modified field). Returns a `UserReadModel`
reflecting the updated state.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class UserUpdateInfosServlet
        class BaseApiServlet
        class UserUpdateInfosRequest
    }

    namespace Application {
        class UserUpdateInfosCommand
        class UserUpdateInfosCommandHandler {
            +handle(UserUpdateInfosCommand) UserReadModel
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
            +findById(UserId) Optional~User~
            +findByUsername(Username) Optional~User~
            +findByEmail(Email) Optional~User~
            +save(User) void
        }
        class User {
            <<aggregate root>>
            +updateUserName(Username)
            +updateEmail(Email)
        }
    }

    namespace Infrastructure {
        class H2UserRepository
    }

    UserUpdateInfosServlet --|> BaseApiServlet
    UserUpdateInfosCommand ..|> Command
    UserUpdateInfosCommandHandler ..|> ResultingCommandHandler
    H2UserRepository ..|> UserRepository

    UserUpdateInfosServlet --> UserUpdateInfosCommandHandler : handler
    UserUpdateInfosCommandHandler --> UserRepository : loads & saves

    UserUpdateInfosServlet ..> UserUpdateInfosRequest : parses
    UserUpdateInfosRequest ..> UserUpdateInfosCommand : toCommand()
    UserUpdateInfosCommandHandler ..> User : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `UserException.NotFound` | user not found | 404 |
| `UserException.UserNameAlreadyTaken` | username already taken | 409 |
| `UserException.EmailAlreadyTaken` | email already registered | 409 |
| `UserException.RepositoryFailure` | database / I/O failure | 500 |
