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

## Error mapping

Entry point is `StripeWebhookServlet` (a Stripe webhook, not a REST endpoint) — it answers Stripe with a
status rather than mapping domain exceptions per case:

| Condition | HTTP |
|---|---|
| success, or event other than `checkout.session.completed` | 200 |
| invalid Stripe signature | 400 |
| missing `client_reference_id` | 500 |
| `PurchaseException.NotFound` (unknown purchase) or any other failure | 500 |

Answering 5xx (instead of acknowledging) makes Stripe retry the webhook — the confirmation is not lost.
