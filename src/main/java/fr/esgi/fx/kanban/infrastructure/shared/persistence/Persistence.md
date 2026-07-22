# Persistence Stack (custom JDBC)

Thin layer over raw JDBC: a `JdbcTemplate` centralizes connection opening, parameter binding, row mapping
and transaction management; an abstract `H2Repository` carries the `JdbcTemplate` dependency for all
concrete repos; read projections reuse an abstract `RowMapper` (JSON helper).

## 1. JDBC core & mapping

- `JdbcTemplate.RowMapper<T>` — **functional interface** (`ResultSet -> T`) passed to `queryOne`/
  `queryMany`, in practice via **method references** (`BoardRowMapper::toAggregate`). Shown here as
  `RowMapperFn~T~` to avoid the name clash with the abstract class below.
- `persistence.RowMapper` — **abstract class** that concrete mappers extend to share a static
  `ObjectMapper` (deserializing the JSON columns aggregated by the views).

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB

    class JdbcTemplate {
        -DataSource pool
        +queryOne(String, RowMapper~T~, Object...) Optional~T~
        +queryMany(String, RowMapper~T~, Object...) List~T~
        +update(String, Object...) int
        +insert(String, Object...) Long
        +transaction(TransactionCallback)
    }
    class RowMapperFn~T~ {
        <<functional interface>>
        +map(ResultSet) T
    }
    class TransactionCallback {
        <<functional interface>>
    }
    class H2Repository {
        <<abstract>>
        #JdbcTemplate database
    }
    class RowMapper {
        <<abstract>>
        #ObjectMapper OBJECT_MAPPER$
    }
    class BoardRowMapper
    class TaskReadModelRowMapper

    H2Repository --> JdbcTemplate : database
    JdbcTemplate ..> RowMapperFn : applies (nested)
    JdbcTemplate ..> TransactionCallback : runs (nested)
    BoardRowMapper --|> RowMapper
    TaskReadModelRowMapper --|> RowMapper
```

## 2. H2 adapters and the ports they realize

Every concrete repository extends `H2Repository` (for the shared `JdbcTemplate`) and **realizes** one or
more ports. The write repos also realize the **cross-context checker ports** (the anti-corruption seams):
`H2BoardRepository` answers task/user questions, `H2TaskRepository` answers board questions.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    class H2Repository {
        <<abstract>>
    }

    class H2BoardRepository
    class H2TaskRepository
    class H2UserRepository
    class H2BoardQueryRepository
    class H2TaskQueryRepository
    class H2UserQueryRepository
    class H2BoardPurchaseRepository
    class OutboxWriter

    class BoardRepository {
        <<interface>>
    }
    class BoardMembershipChecker {
        <<interface>>
    }
    class TaskIntegrityChecker {
        <<interface>>
    }
    class BoardOwnershipChecker {
        <<interface>>
    }
    class TaskRepository {
        <<interface>>
    }
    class TaskDependenciesChecker {
        <<interface>>
    }
    class MemberAssignmentCleaner {
        <<interface>>
    }
    class TaskMovementRecorder {
        <<interface>>
    }
    class UserRepository {
        <<interface>>
    }
    class UserExistenceChecker {
        <<interface>>
    }
    class BoardQueryRepository {
        <<interface>>
    }
    class TaskQueryRepository {
        <<interface>>
    }
    class UserQueryRepository {
        <<interface>>
    }
    class BoardPurchaseRepository {
        <<interface>>
    }

    %% every adapter builds on the JDBC base (H2Repository written as source → placed on the left)
    H2Repository <|-- H2BoardRepository
    H2Repository <|-- H2TaskRepository
    H2Repository <|-- H2UserRepository
    H2Repository <|-- H2BoardQueryRepository
    H2Repository <|-- H2TaskQueryRepository
    H2Repository <|-- H2UserQueryRepository
    H2Repository <|-- H2BoardPurchaseRepository
    H2Repository <|-- OutboxWriter

    %% board write adapter — own port + cross-context checkers (task, user)
    H2BoardRepository ..|> BoardRepository
    H2BoardRepository ..|> BoardMembershipChecker
    H2BoardRepository ..|> TaskIntegrityChecker
    H2BoardRepository ..|> BoardOwnershipChecker

    %% task write adapter — own port + cross-context checkers (board)
    H2TaskRepository ..|> TaskRepository
    H2TaskRepository ..|> TaskDependenciesChecker
    H2TaskRepository ..|> MemberAssignmentCleaner
    H2TaskRepository ..|> TaskMovementRecorder

    %% user write adapter — own port + cross-context checker (board)
    H2UserRepository ..|> UserRepository
    H2UserRepository ..|> UserExistenceChecker

    %% read adapters — a single query port each
    H2BoardQueryRepository ..|> BoardQueryRepository
    H2TaskQueryRepository ..|> TaskQueryRepository
    H2UserQueryRepository ..|> UserQueryRepository

    %% purchase write adapter
    H2BoardPurchaseRepository ..|> BoardPurchaseRepository
```

> Reading the checkers: a port lives in the context that *needs* it, and is realized by the infrastructure
> of the context that *owns the data*. E.g. `TaskDependenciesChecker` is declared by the board context but
> realized by `H2TaskRepository`, so board can ask "is any task still using this column?" without importing
> the Task aggregate. `OutboxWriter` extends `H2Repository` too but realizes no port — it is used *by* the
> write repos (same transaction), not injected as an adapter.
