# User Register

Creates an account. Checks username and email uniqueness, hashes the password (`PasswordHasher`), then
persists the new `User` aggregate.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class UserRegisterServlet
        class BaseApiServlet
        class UserRegisterRequest
    }

    namespace Application {
        class UserRegisterCommand
        class UserRegisterCommandHandler {
            +handle(UserRegisterCommand) void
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
            +findByUsername(Username) Optional~User~
            +findByEmail(Email) Optional~User~
            +add(User) void
        }
        class PasswordHasher {
            <<interface>>
            +hash(String) HashedPassword
        }
        class User {
            <<aggregate root>>
            +create(...)$ User
        }
    }

    namespace Infrastructure {
        class H2UserRepository
        class BcryptPasswordHasher
    }

    UserRegisterServlet --|> BaseApiServlet
    UserRegisterCommand ..|> Command
    UserRegisterCommandHandler ..|> CommandHandler
    H2UserRepository ..|> UserRepository
    BcryptPasswordHasher ..|> PasswordHasher

    UserRegisterServlet --> UserRegisterCommandHandler : handler
    UserRegisterCommandHandler --> UserRepository : checks uniqueness & persists
    UserRegisterCommandHandler --> PasswordHasher : passwordHasher

    UserRegisterServlet ..> UserRegisterRequest : parses
    UserRegisterRequest ..> UserRegisterCommand : toCommand()
    UserRegisterCommandHandler ..> User : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `UserException.EmailAlreadyTaken` | email already registered | 409 |
| `UserException.UserNameAlreadyTaken` | username already taken | 409 |
| `UserException.RepositoryFailure` | database / I/O failure | 500 |
