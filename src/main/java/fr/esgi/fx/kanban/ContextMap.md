# Bounded Context Map

The five bounded contexts and how they talk to each other. Every cross-context call goes through a
**port** (anti-corruption): the calling context declares an interface, the other context's infrastructure
realizes it. **No context ever imports another's aggregate** — only identities (value objects) cross the
boundary.

```mermaid
flowchart TB
    USER["User"]
    BOARD["Board"]
    TASK["Task"]
    PURCHASE["Purchase"]
    SHARED["Shared kernel<br/>Email · Color · Label · Command / Query · DomainEvent · EmailSender"]

    BOARD -->|"TaskDependenciesChecker<br/>MemberAssignmentCleaner"| TASK
    TASK -->|"BoardMembershipChecker<br/>TaskIntegrityChecker"| BOARD
    BOARD -->|"UserExistenceChecker"| USER
    TASK -->|"UserQueryRepository<br/>(assignment email)"| USER
    PURCHASE -->|"UserQueryRepository<br/>(buyer email)"| USER
    PURCHASE -.->|"BoardPurchaseConfirmedEvent<br/>→ CreateBoard (outbox)"| BOARD

    USER -.-> SHARED
    BOARD -.-> SHARED
    TASK -.-> SHARED
    PURCHASE -.-> SHARED
```

## How to read it

- **Solid arrow `A → B`** — `A` depends on a **port it owns**, realized by `B`'s infrastructure. Example:
  `Board → Task` because `Board` needs to check whether tasks still use a column/type before deleting it
  (`TaskDependenciesChecker`), and `H2TaskRepository` provides the answer.
- **Dotted arrow** — asynchronous, via the outbox: `Purchase → Board` is not a direct call but the
  `BoardPurchaseConfirmedEvent` dispatched to a listener that invokes `CreateBoard`.
- **Dotted `→ Shared`** — every context builds on the shared kernel (transverse value objects, CQRS
  abstractions, email/event ports). See `SharedKernel.md`.

## Cross-context ports

| Port (declared by) | Realized by (infra of) | Purpose |
|--------------------|------------------------|---------|
| `TaskDependenciesChecker` (Board) | `H2TaskRepository` (Task) | block deleting a column/type still used by tasks |
| `MemberAssignmentCleaner` (Board) | `H2TaskRepository` (Task) | unassign a removed member from their tasks |
| `BoardMembershipChecker` (Task) | `H2BoardRepository` (Board) | verify the author is a board member |
| `TaskIntegrityChecker` (Task) | `H2BoardRepository` (Board) | column + type belong to the board |
| `UserExistenceChecker` (Board) | `H2UserRepository` (User) | check an account exists before adding it |
| `UserQueryRepository` (Application) | `H2UserQueryRepository` (User) | read a user (buyer email, assignee email) |
| `BoardPurchaseConfirmedEvent` (Purchase) | outbox → `CreateBoard` (Board) | materialize the board after payment |
