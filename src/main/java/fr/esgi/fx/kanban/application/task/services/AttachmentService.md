# Attachment Service

Attachments do **not** go through a command/handler but through an **application service**
(`AttachmentService`) exposing two operations: `add` and `remove`. Reason: the flow handles a binary
stream (`InputStream`) and coordinates two resources — file storage (`AttachmentStorage`, implemented by
`FilesystemAttachmentStorage`) and the `Task` aggregate — which does not fit the "one command → one
state" contract. The bytes never flow through the domain (see the port).

**Cross-context adapter**: `BoardMembershipChecker` (task port) implemented by `H2BoardRepository`
(board infra) — the author must be a board member.

## Add Attachment

Streams the binary to storage, then attaches the reference to the task. If the `save` fails after the
write, the stored file is deleted (best-effort **rollback**).

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class AddAttachmentServlet
        class BaseApiServlet
    }

    namespace Application {
        class AttachmentService {
            +add(UserId, TaskId, InputStream, String) AttachmentId
        }
        class AttachmentStorage {
            <<interface>>
            +store(AttachmentId, InputStream, String) String
            +delete(String) void
        }
        class BoardMembershipChecker {
            <<interface>>
            +isMember(UserId, BoardId) boolean
        }
    }

    namespace Domain {
        class TaskRepository {
            <<interface>>
            +findById(TaskId) Optional~Task~
            +save(Task) void
        }
        class Task {
            <<aggregate root>>
            +attach(AttachmentId, String, FileName, UserId) AttachmentId
        }
        class Attachment {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
        class H2BoardRepository
        class FilesystemAttachmentStorage
    }

    AddAttachmentServlet --|> BaseApiServlet
    H2TaskRepository ..|> TaskRepository
    H2BoardRepository ..|> BoardMembershipChecker
    FilesystemAttachmentStorage ..|> AttachmentStorage

    AddAttachmentServlet --> AttachmentService : service
    AttachmentService --> TaskRepository : loads & saves
    AttachmentService --> AttachmentStorage : storage
    AttachmentService --> BoardMembershipChecker : membershipChecker
    Task *-- Attachment : attachments

    AttachmentService ..> Task : orchestrates
```

## Remove Attachment

Removes the reference from the task, then deletes the file from storage.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class RemoveAttachmentServlet
        class BaseApiServlet
        class RemoveAttachmentRequest
    }

    namespace Application {
        class AttachmentService {
            +remove(UserId, TaskId, AttachmentId) void
        }
        class AttachmentStorage {
            <<interface>>
            +delete(String) void
        }
        class BoardMembershipChecker {
            <<interface>>
            +isMember(UserId, BoardId) boolean
        }
    }

    namespace Domain {
        class TaskRepository {
            <<interface>>
            +findById(TaskId) Optional~Task~
            +save(Task) void
        }
        class Task {
            <<aggregate root>>
            +removeAttachment(AttachmentId)
        }
        class Attachment {
            <<entity>>
        }
    }

    namespace Infrastructure {
        class H2TaskRepository
        class H2BoardRepository
        class FilesystemAttachmentStorage
    }

    RemoveAttachmentServlet --|> BaseApiServlet
    H2TaskRepository ..|> TaskRepository
    H2BoardRepository ..|> BoardMembershipChecker
    FilesystemAttachmentStorage ..|> AttachmentStorage

    RemoveAttachmentServlet --> AttachmentService : service
    AttachmentService --> TaskRepository : loads & saves
    AttachmentService --> AttachmentStorage : storage
    AttachmentService --> BoardMembershipChecker : membershipChecker
    Task *-- Attachment : attachments

    RemoveAttachmentServlet ..> RemoveAttachmentRequest : parses
    AttachmentService ..> Task : orchestrates
```

## Error mapping — Add

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | missing or invalid uploaded file | 400 |
| `IdentifierException` | malformed task id | 400 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.Unauthorized` | author is not a board member | 403 |
| `FileNameException` | invalid file name | 422 |
| `AttachmentStorage.Failure` | file storage error | 500 |

## Error mapping — Remove

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `TaskException.NotFound` | task not found | 404 |
| `TaskException.AttachmentNotFound` | attachment not found | 404 |
| `TaskException.Unauthorized` | author is not a board member | 403 |
| `TaskException.RepositoryFailure` | database / I/O failure | 500 |
