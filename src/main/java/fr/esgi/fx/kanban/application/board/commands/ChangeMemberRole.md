# Change Member Role

Changes a board member's role. Authorization: **OWNER** role.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class ChangeMemberRoleServlet
        class BaseApiServlet
        class ChangeMemberRoleRequest
    }

    namespace Application {
        class ChangeMemberRoleCommand
        class ChangeMemberRoleCommandHandler {
            +handle(ChangeMemberRoleCommand) void
        }
        class Command {
            <<interface>>
        }
        class CommandHandler~C~ {
            <<interface>>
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
            +changeMemberRole(UserId, BoardRole)
        }
        class BoardMember {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
    }

    ChangeMemberRoleServlet --|> BaseApiServlet
    ChangeMemberRoleCommand ..|> Command
    ChangeMemberRoleCommandHandler ..|> CommandHandler
    H2BoardRepository ..|> BoardRepository

    ChangeMemberRoleServlet --> ChangeMemberRoleCommandHandler : handler
    ChangeMemberRoleCommandHandler --> BoardRepository : loads & saves
    Board *-- BoardMember : members

    ChangeMemberRoleServlet ..> ChangeMemberRoleRequest : parses
    ChangeMemberRoleRequest ..> ChangeMemberRoleCommand : toCommand()
    ChangeMemberRoleCommandHandler ..> Board : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `BoardException.NotFound` | target board does not exist | 404 |
| `BoardException.Unauthorized` | role below OWNER | 403 |
| `BoardException.OwnerProtected` | cannot change the owner's role | 409 |
| `BoardException.OwnerAssignmentForbidden` | cannot grant the OWNER role | 409 |
| `BoardException.MemberNotFound` | member not on the board | 404 |
| `BoardException.RepositoryFailure` | database / I/O failure | 500 |
