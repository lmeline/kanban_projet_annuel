# Add Member

Adds a member to the board. **Cross-context adapter**: `UserExistenceChecker` (board application port)
implemented by `H2UserRepository` (**user** infra) — checks the account exists before adding.
Authorization: **OWNER** role.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class AddMemberServlet
        class BaseApiServlet
        class AddMemberRequest
    }

    namespace Application {
        class AddMemberCommand
        class AddMemberCommandHandler {
            +handle(AddMemberCommand) UserId
        }
        class Command {
            <<interface>>
        }
        class ResultingCommandHandler~C,R~ {
            <<interface>>
        }
        class UserExistenceChecker {
            <<interface>>
            +exists(UserId) boolean
        }
    }

    namespace Domain {
        class BoardRepository {
            <<interface>>
            +findById(BoardId) Optional~Board~
            +save(Board) void
        }
        class Board {
            <<aggregate root>>
            +requireRole(UserId, BoardRole)
            +addMember(UserId)
        }
        class BoardMember {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
        class H2UserRepository
    }

    AddMemberServlet --|> BaseApiServlet
    AddMemberCommand ..|> Command
    AddMemberCommandHandler ..|> ResultingCommandHandler
    H2BoardRepository ..|> BoardRepository
    H2UserRepository ..|> UserExistenceChecker

    AddMemberServlet --> AddMemberCommandHandler : handler
    AddMemberCommandHandler --> BoardRepository : loads & saves
    AddMemberCommandHandler --> UserExistenceChecker : userExistenceChecker
    Board *-- BoardMember : members

    AddMemberServlet ..> AddMemberRequest : parses
    AddMemberRequest ..> AddMemberCommand : toCommand()
    AddMemberCommandHandler ..> Board : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `BoardException.NotFound` | target board does not exist | 404 |
| `BoardException.Unauthorized` | role below OWNER | 403 |
| `BoardException.MemberAlreadyPresent` | user already a member | 409 |
| `BoardException.UnknownUser` | account does not exist | 404 |
| `BoardException.RepositoryFailure` | database / I/O failure | 500 |
