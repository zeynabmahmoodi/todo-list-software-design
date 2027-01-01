# Layered architecture and responsibilities

```text
CLI / Presentation
       |
       v
Application Services
       |
       v
Repository Interfaces
       |
       v
In-memory Repository Implementations
       |
       v
Shared In-memory State
```

## CLI layer

- Reads commands and input.
- Parses primitive values and formats output.
- Calls `AuthService` and `TodoService` only.
- Does not import or access repository or storage classes.

## Service layer

- `AuthService`: registration, login, logout, password verification and current-user context.
- `TodoService`: list/task use cases, ownership checks, validation, overdue filtering and sorting.
- Receives repositories through constructors.
- Depends on `UserRepository`, `TodoListRepository`, `TaskRepository`, and `CurrentUserProvider` abstractions.

## Repository layer

- Defines persistence contracts independent of storage technology.
- Uses `Optional` / empty collections for absent results.
- Uses `DataAccessException` for infrastructure failures.

## Infrastructure layer

- `InMemoryUserRepository`, `InMemoryTodoListRepository`, and `InMemoryTaskRepository` implement their matching interfaces.
- They share one `InMemoryDatabase` instance so generated IDs and stored records remain consistent.
- Only the composition root (`Main`) creates concrete repository implementations.

## Composition root

`Main` creates the in-memory repository adapters and injects them into services. A future database implementation can replace the adapters without changing CLI or application-service code.
