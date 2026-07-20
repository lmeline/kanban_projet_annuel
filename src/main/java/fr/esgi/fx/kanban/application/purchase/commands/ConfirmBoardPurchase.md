# Confirm Board Purchase

Confirms a purchase after payment. The entry point is `StripeWebhookServlet` (infra), which rebuilds the
command from the Stripe event. The `BoardPurchase.confirm()` aggregate method is **idempotent** and emits
a `BoardPurchaseConfirmedEvent`; the event is persisted with the aggregate (outbox) then dispatched later
to the listener. The handler does **not** create the board itself.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Infrastructure {
        class StripeWebhookServlet
        class H2BoardPurchaseRepository
    }

    namespace Application {
        class ConfirmBoardPurchaseCommand
        class ConfirmBoardPurchaseCommandHandler {
            +handle(ConfirmBoardPurchaseCommand) void
        }
        class Command {
            <<interface>>
        }
        class CommandHandler~C~ {
            <<interface>>
        }
        class BoardPurchaseRepository {
            <<interface>>
            +findById(PurchaseId) Optional~BoardPurchase~
            +save(BoardPurchase) void
        }
    }

    namespace Domain {
        class BoardPurchase {
            <<aggregate root>>
            +confirm()
            +pullEvents() List~DomainEvent~
        }
        class BoardPurchaseConfirmedEvent {
            <<domain event>>
        }
    }

    ConfirmBoardPurchaseCommand ..|> Command
    ConfirmBoardPurchaseCommandHandler ..|> CommandHandler
    H2BoardPurchaseRepository ..|> BoardPurchaseRepository

    StripeWebhookServlet --> ConfirmBoardPurchaseCommandHandler : handler
    ConfirmBoardPurchaseCommandHandler --> BoardPurchaseRepository : loads & saves

    StripeWebhookServlet ..> ConfirmBoardPurchaseCommand : builds
    ConfirmBoardPurchaseCommandHandler ..> BoardPurchase : orchestrates
    BoardPurchase ..> BoardPurchaseConfirmedEvent : emits
```
