# Task Assigned (listener)

Reacts to the `TaskAssignedEvent` (emitted when a task is assigned) to **notify the new assignee by
email**. The listener re-reads the current task and recipient state on the read side, renders a template,
then sends the email. Driven by the outbox (at-least-once delivery); if the user no longer exists, a
`NotificationException.RecipientNotFound` is raised.

**Shared** ports (shared context): `EmailSender` (→ `CommonsEmailSender`) and `EmailTemplateRenderer`
(→ `ThymeleafEmailTemplateRenderer`). Cross-context read via `UserQueryRepository` (→ `H2UserQueryRepository`).

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Application {
        class TaskAssignedEvent
        class TaskAssignedListener {
            +handle(TaskAssignedEvent)
        }
        class TaskQueryRepository {
            <<interface>>
            +retrieveTask(TaskId) Optional~TaskReadModel~
        }
        class UserQueryRepository {
            <<interface>>
            +retrieveUser(UserId) Optional~UserReadModel~
        }
        class EmailSender {
            <<interface>>
            +send(Email, EmailContent)
        }
        class EmailTemplateRenderer {
            <<interface>>
            +render(...) String
        }
    }

    namespace Infrastructure {
        class H2TaskQueryRepository
        class H2UserQueryRepository
        class CommonsEmailSender
        class ThymeleafEmailTemplateRenderer
    }

    H2TaskQueryRepository ..|> TaskQueryRepository
    H2UserQueryRepository ..|> UserQueryRepository
    CommonsEmailSender ..|> EmailSender
    ThymeleafEmailTemplateRenderer ..|> EmailTemplateRenderer

    TaskAssignedListener --> TaskQueryRepository : taskQueryRepository
    TaskAssignedListener --> UserQueryRepository : userQueryRepository
    TaskAssignedListener --> EmailTemplateRenderer : templateRenderer
    TaskAssignedListener --> EmailSender : emailSender

    TaskAssignedListener ..> TaskAssignedEvent : reacts to
```

## Error handling

No HTTP contract: this listener runs in the outbox worker. If the recipient no longer exists it raises
`NotificationException.RecipientNotFound`; an SMTP failure raises `EmailSender.Failure`. Either way the
event is retried by the worker and eventually dead-lettered.
