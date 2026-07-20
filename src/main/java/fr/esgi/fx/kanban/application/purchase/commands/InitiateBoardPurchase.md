# Initiate Board Purchase

Starts a board purchase: creates a `BoardPurchase` aggregate (which **pre-generates** the future board's
`boardId`), persists it as PENDING, then opens a payment session via `CheckoutGateway` (Stripe). Returns
the checkout URL. Cross-context read of the buyer's email via `UserQueryRepository`.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    namespace Presentation {
        class BoardCheckoutServlet
        class BaseApiServlet
        class BoardCheckoutRequest
    }

    namespace Application {
        class InitiateBoardPurchaseCommand
        class InitiateBoardPurchaseCommandHandler {
            +handle(InitiateBoardPurchaseCommand) String
        }
        class Command {
            <<interface>>
        }
        class ResultingCommandHandler~C,R~ {
            <<interface>>
        }
        class BoardPurchaseRepository {
            <<interface>>
            +save(BoardPurchase) void
        }
        class CheckoutGateway {
            <<interface>>
            +createSession(PurchaseId, BoardId, Email) CheckoutSession
        }
        class UserQueryRepository {
            <<interface>>
            +retrieveUser(UserId) Optional~UserReadModel~
        }
    }

    namespace Domain {
        class BoardPurchase {
            <<aggregate root>>
            +create(...)$ BoardPurchase
        }
    }

    namespace Infrastructure {
        class H2BoardPurchaseRepository
        class StripeCheckoutGateway
        class H2UserQueryRepository
    }

    BoardCheckoutServlet --|> BaseApiServlet
    InitiateBoardPurchaseCommand ..|> Command
    InitiateBoardPurchaseCommandHandler ..|> ResultingCommandHandler
    H2BoardPurchaseRepository ..|> BoardPurchaseRepository
    StripeCheckoutGateway ..|> CheckoutGateway
    H2UserQueryRepository ..|> UserQueryRepository

    BoardCheckoutServlet --> InitiateBoardPurchaseCommandHandler : handler
    InitiateBoardPurchaseCommandHandler --> BoardPurchaseRepository : saves
    InitiateBoardPurchaseCommandHandler --> CheckoutGateway : checkoutGateway
    InitiateBoardPurchaseCommandHandler --> UserQueryRepository : userQueryRepository

    BoardCheckoutServlet ..> BoardCheckoutRequest : parses
    BoardCheckoutRequest ..> InitiateBoardPurchaseCommand : toCommand()
    InitiateBoardPurchaseCommandHandler ..> BoardPurchase : orchestrates
```
