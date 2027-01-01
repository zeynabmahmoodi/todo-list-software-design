# Repository contracts

The service layer depends only on repository interfaces. Each interface defines absence and failure separately.

## UserRepository

- `findByUsername(username)`: `Optional.empty()` means no matching account.
- `findById(id)`: `Optional.empty()` means no user with that ID.
- `saveNew(username, passwordHash)`: creates a user and returns its generated ID. A duplicate username raises `DuplicateUsernameException`.
- Infrastructure problems raise `DataAccessException`.

## TodoListRepository

- `findById(id)`: `Optional.empty()` means the list does not exist.
- `findAllByOwnerId(ownerId)`: an empty list means the user has no lists.
- `existsByOwnerIdAndName(ownerId, name)`: exact, case-sensitive comparison of normalized stored names.
- `saveNew(...)`: creates a list and returns it.
- `deleteById(id)`: removes the list if present. The service enforces the business rule that only an empty list may be deleted.

## TaskRepository

- `findById(id)`: `Optional.empty()` means the task does not exist.
- `findAllByListId(id)` and `findAll()`: empty lists mean no matching tasks.
- `saveNew(...)`: creates a task with a repository-generated ID.
- `update(task)`: updates an existing task. An attempt to update a missing row is an infrastructure/consistency failure.
- `deleteById(id)`: removes the task if present.

## Important distinction

A missing record is a normal query outcome and is represented by `Optional.empty()` or an empty collection. A storage failure is exceptional and is represented by `DataAccessException`. The service maps missing or foreign-owned resources to the same user-facing `مورد یافت نشد.` message, while the CLI reports storage failures separately.
