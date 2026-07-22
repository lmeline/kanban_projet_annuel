# User Change Password

Changes the password: verifies the current one via `PasswordHasher`, rejects an identical new password,
then persists the hash. The plaintext password never touches the database.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class UserChangePasswordServlet
        class BaseApiServlet
        class UserChangePasswordRequest
    }

    namespace Application {
        class UserChangePasswordCommand
        class UserChangePasswordCommandHandler {
            +handle(UserChangePasswordCommand) void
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
            +save(User) void
        }
        class PasswordHasher {
            <<interface>>
            +hash(String) HashedPassword
            +matches(String, HashedPassword) boolean
        }
        class User {
            <<aggregate root>>
            +updatePassword(HashedPassword)
        }
    }

    namespace Infrastructure {
        class H2UserRepository
        class BcryptPasswordHasher
    }

    UserChangePasswordServlet --|> BaseApiServlet
    UserChangePasswordCommand ..|> Command
    UserChangePasswordCommandHandler ..|> CommandHandler
    H2UserRepository ..|> UserRepository
    BcryptPasswordHasher ..|> PasswordHasher

    UserChangePasswordServlet --> UserChangePasswordCommandHandler : handler
    UserChangePasswordCommandHandler --> UserRepository : loads & saves
    UserChangePasswordCommandHandler --> PasswordHasher : passwordHasher

    UserChangePasswordServlet ..> UserChangePasswordRequest : parses
    UserChangePasswordRequest ..> UserChangePasswordCommand : toCommand()
    UserChangePasswordCommandHandler ..> User : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `UserException.InvalidCredentials` | wrong current password | 401 |
| `UserException.IdenticalPassword` | new password identical to the current one | 400 |
| `UserException.NotFound` | user not found | 404 |
| `UserException.RepositoryFailure` | database / I/O failure | 500 |
