# Domain Model

Rich structure of the four aggregates (roots, entities, key value objects, behaviour and domain events).
Distinct from `MCD.md`, which is data-oriented (tables); here the focus is behaviour and invariants.
Value objects are shown as field types (`BoardId`, `Label`, `Color`, …) — all immutable and self-validating.

## Board aggregate

Owns its columns, task types and members. All mutations go through the root, which enforces role
authorization (`requireRole`) and uniqueness / minimum-count invariants.

```mermaid
classDiagram
    direction LR

    class Board {
        <<aggregate root>>
        -BoardId id
        -BoardTitle title
        -Color color
        +create(BoardId, BoardTitle, Color, UserId owner)$ Board
        +rename(BoardTitle)
        +changeColor(Color)
        +requireRole(UserId, BoardRole)
        +addMember(UserId)
        +changeMemberRole(UserId, BoardRole)
        +removeMember(UserId)
        +addColumn(Label, Color) ColumnId
        +removeColumn(ColumnId)
        +updateColumnInfos(ColumnId, Label, Color)
        +rearrangeColumns(List~ColumnId~)
        +findColumnById(ColumnId) Column
        +addTaskType(Label, Color) TaskTypeId
        +removeTaskType(TaskTypeId)
        +updateTaskTypeInfos(TaskTypeId, Label, Color)
        +findTaskTypeById(TaskTypeId) TaskType
    }
    class Column {
        <<entity>>
        -ColumnId id
        -Label label
        -Color color
        +rename(Label)
        +changeColor(Color)
    }
    class TaskType {
        <<entity>>
        -TaskTypeId id
        -Label label
        -Color color
        +rename(Label)
        +changeColor(Color)
    }
    class BoardMember {
        <<entity>>
        -UserId id
        -BoardRole role
        +changeRole(BoardRole)
    }
    class BoardRole {
        <<enumeration>>
        MEMBER
        ADMIN
        OWNER
    }

    Board "1" *-- "1..*" Column : columns
    Board "1" *-- "1..*" TaskType : taskTypes
    Board "1" *-- "1..*" BoardMember : members
    BoardMember --> BoardRole
```

## Task aggregate

Owns its comments and attachments. Accumulates domain events (`pullEvents`), notably `TaskAssignedEvent`
emitted when the assignee actually changes.

```mermaid
classDiagram
    direction LR

    class Task {
        <<aggregate root>>
        -TaskId id
        -BoardId boardId
        -TaskTitle title
        -Content content
        -Priority priority
        -TaskTypeId taskTypeId
        -ColumnId columnId
        -Position position
        -UserId assigneeId
        +create(...)$ Task
        +rename(TaskTitle)
        +editContent(Content)
        +clearContent()
        +changePriority(Priority)
        +changeTaskType(TaskTypeId)
        +moveTo(ColumnId, Position)
        +assignUser(UserId)
        +unassignUser()
        +addComment(UserId, Content) CommentId
        +updateComment(CommentId, UserId, Content)
        +removeComment(CommentId, UserId)
        +attach(AttachmentId, String, FileName, UserId) AttachmentId
        +removeAttachment(AttachmentId)
        +pullEvents() List~DomainEvent~
    }
    class Comment {
        <<entity>>
        -CommentId id
        -UserId authorId
        -Content content
        +updateContent(UserId editor, Content)
    }
    class Attachment {
        <<entity>>
        -AttachmentId id
        -String filepath
        -FileName fileName
        -UserId uploadedById
    }
    class Priority {
        <<enumeration>>
        LOW
        MEDIUM
        HIGH
    }
    class TaskAssignedEvent {
        <<domain event>>
    }

    Task "1" *-- "0..*" Comment : comments
    Task "1" *-- "0..*" Attachment : attachments
    Task --> Priority
    Task ..> TaskAssignedEvent : emits
```

## User aggregate

No child entities — a small aggregate whose value objects carry the invariants (unique username/email,
always-hashed password).

```mermaid
classDiagram
    direction LR

    class User {
        <<aggregate root>>
        -UserId id
        -UserName userName
        -Email email
        -HashedPassword password
        +create(UserName, Email, HashedPassword)$ User
        +updatePassword(HashedPassword)
        +updateUserName(UserName)
        +updateEmail(Email)
    }
```

## BoardPurchase aggregate

Pre-generates the future `boardId` at `start()`; `confirm()` is idempotent and emits
`BoardPurchaseConfirmedEvent` so the board is materialized later (see `PAYMENT_FLOW.md`).

```mermaid
classDiagram
    direction LR

    class BoardPurchase {
        <<aggregate root>>
        -PurchaseId id
        -BoardId boardId
        -UserId userId
        -BoardTitle title
        -Color color
        -PurchaseStatus status
        +start(UserId, BoardTitle, Color)$ BoardPurchase
        +confirm()
        +pullEvents() List~DomainEvent~
    }
    class PurchaseStatus {
        <<enumeration>>
        PENDING
        CONFIRMED
    }
    class BoardPurchaseConfirmedEvent {
        <<domain event>>
    }

    BoardPurchase --> PurchaseStatus
    BoardPurchase ..> BoardPurchaseConfirmedEvent : emits (on confirm)
```

> Cross-context value objects: `Task` and `BoardPurchase` reference `BoardId` / `UserId` (identities owned
> by the board and user contexts). Identities are passed by value — no aggregate is imported across
> contexts.
