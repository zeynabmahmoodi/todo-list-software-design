# SOLID refactoring record

## Before refactoring (Stage 2)

- `AuthService` and `TodoService` depended directly on `InMemoryDatabase`.
- Business rules and use cases were mixed with a concrete storage implementation.
- Replacing in-memory storage with another persistence mechanism would require editing service classes.
- The password hashing algorithm was also represented by a concrete class dependency.

## After refactoring (Stage 3)

- `UserRepository`, `TodoListRepository`, and `TaskRepository` define persistence contracts.
- Three matching in-memory adapters implement those contracts.
- `AuthService` receives `UserRepository` and `PasswordHasher` through its constructor.
- `TodoService` receives `TodoListRepository`, `TaskRepository`, `CurrentUserProvider`, and `Clock` through its constructor.
- `Main` is the composition root and is the only application class that selects concrete adapters.
- The CLI talks only to application services.
- Repository absence and storage failure are represented differently.

## SOLID mapping

### S — Single Responsibility Principle

- `ConsoleApp` handles console interaction and output.
- `AuthService` handles account/session use cases.
- `TodoService` handles list and task use cases.
- Repository adapters handle persistence operations.
- `Pbkdf2PasswordHasher` handles the PBKDF2 hashing algorithm.

### O — Open/Closed Principle

- A new repository implementation can be added by implementing an existing repository interface.
- Application services do not need modification when the storage implementation changes.
- A different password-hashing strategy can be supplied through `PasswordHasher`.

### L — Liskov Substitution Principle

- Each in-memory repository implements the behavior promised by its interface.
- Empty searches return empty results; implementations do not invent special "not found" exceptions for ordinary absence.
- Implementations preserve the declared repository contracts.

### I — Interface Segregation Principle

- User, list, and task persistence are split into focused interfaces.
- Services depend only on the repository capabilities they need.
- Password hashing and current-user access are also expressed as small interfaces.

### D — Dependency Inversion Principle

- High-level services depend on repository and password-hashing abstractions.
- Concrete in-memory adapters are selected and wired only in `Main`.
- Constructor injection makes dependencies explicit and testable.
