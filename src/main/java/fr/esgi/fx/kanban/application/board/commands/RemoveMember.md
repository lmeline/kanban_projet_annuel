# Remove Member

Removes a member from the board. **Cross-context adapter**: `MemberAssignmentCleaner` (board port)
implemented by `H2TaskRepository` (task infra) — unassigns the removed member from the tasks they were
assigned to. Authorization: **OWNER** role (except voluntary leave).

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RemoveMemberServlet
        class BaseApiServlet
        class RemoveMemberRequest
    }

    namespace Application {
        class RemoveMemberCommand
        class RemoveMemberCommandHandler {
            +handle(RemoveMemberCommand) void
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
        class MemberAssignmentCleaner {
            <<interface>>
            +unassignRelatedTasks(BoardId, UserId)
        }
        class Board {
            <<aggregate root>>
            +requireRole(UserId, BoardRole)
            +removeMember(UserId)
        }
        class BoardMember {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2BoardRepository
        class H2TaskRepository
    }

    RemoveMemberServlet --|> BaseApiServlet
    RemoveMemberCommand ..|> Command
    RemoveMemberCommandHandler ..|> CommandHandler
    H2BoardRepository ..|> BoardRepository
    H2TaskRepository ..|> MemberAssignmentCleaner

    RemoveMemberServlet --> RemoveMemberCommandHandler : handler
    RemoveMemberCommandHandler --> BoardRepository : loads & saves
    RemoveMemberCommandHandler --> MemberAssignmentCleaner : memberAssignmentCleaner
    Board *-- BoardMember : members

    RemoveMemberServlet ..> RemoveMemberRequest : parses
    RemoveMemberRequest ..> RemoveMemberCommand : toCommand()
    RemoveMemberCommandHandler ..> Board : orchestrates
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `BoardException.NotFound` | target board does not exist | 404 |
| `BoardException.MemberNotFound` | member not on the board | 404 |
| `BoardException.Unauthorized` | role below OWNER | 403 |
| `BoardException.OwnerProtected` | cannot remove the owner | 409 |
| `BoardException.RepositoryFailure` | database / I/O failure | 500 |
