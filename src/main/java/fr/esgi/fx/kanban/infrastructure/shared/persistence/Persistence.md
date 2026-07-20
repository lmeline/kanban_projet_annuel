# Persistence Stack (custom JDBC)

Thin layer over raw JDBC: a `JdbcTemplate` centralizes connection opening, parameter binding, row mapping
and transaction management; an abstract `H2Repository` carries the `JdbcTemplate` dependency for all
concrete repos; read projections reuse an abstract `RowMapper` (JSON helper).

## Two `RowMapper`s not to confuse

- `JdbcTemplate.RowMapper<T>` — **functional interface** (`ResultSet -> T`) passed to `queryOne`/
  `queryMany`, in practice via **method references** (`BoardRowMapper::toAggregate`).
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
    class H2BoardRepository
    class H2TaskRepository
    class H2BoardQueryRepository
    class OutboxWriter

    class BoardRepository {
        <<interface>>
    }
    class TaskRepository {
        <<interface>>
    }
    class BoardQueryRepository {
        <<interface>>
    }

    class RowMapper {
        <<abstract>>
        #ObjectMapper OBJECT_MAPPER$
    }
    class BoardRowMapper
    class TaskReadModelRowMapper

    JdbcTemplate +-- RowMapperFn : RowMapper~T~
    JdbcTemplate +-- TransactionCallback

    H2BoardRepository --|> H2Repository
    H2TaskRepository --|> H2Repository
    H2BoardQueryRepository --|> H2Repository
    OutboxWriter --|> H2Repository
    H2Repository --> JdbcTemplate : database

    H2BoardRepository ..|> BoardRepository
    H2TaskRepository ..|> TaskRepository
    H2BoardQueryRepository ..|> BoardQueryRepository

    BoardRowMapper --|> RowMapper
    TaskReadModelRowMapper --|> RowMapper

    H2BoardRepository ..> BoardRowMapper : maps via
    H2BoardQueryRepository ..> BoardRowMapper : maps via
    JdbcTemplate ..> RowMapperFn : applies
```

> `RowMapperFn~T~` here represents the nested `JdbcTemplate.RowMapper<T>` interface (renamed in the
> diagram to distinguish it from the abstract `RowMapper` class). The static methods of the concrete
> mappers (`BoardRowMapper::toAggregate`, `TaskReadModelRowMapper::toSummary`) are supplied to
> `JdbcTemplate` as implementations of this functional interface.
