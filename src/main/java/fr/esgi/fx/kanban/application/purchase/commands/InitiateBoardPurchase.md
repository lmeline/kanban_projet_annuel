# Initiate Board Purchase

Starts a board purchase: creates a `BoardPurchase` aggregate (which **pre-generates** the future board's
`boardId`), persists it as PENDING, then opens a payment session via `CheckoutGateway` (Stripe). Returns
the checkout URL. Cross-context read of the buyer's email via `UserQueryRepository`.

```mermaid
v
```

## Error mapping

| Exception | Raised by | HTTP |
|---|---|---|
| `RequestValidationException` | invalid request body | 400 |
| `CheckoutGateway.Failure` | payment provider failure | 502 |
| `PurchaseException.UnknownUser` | buyer account not found (falls to the default handler) | 500 |
| _other_ (e.g. repository failure) | unexpected failure | 500 |
