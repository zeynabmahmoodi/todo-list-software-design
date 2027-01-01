# To Do List — Stage 3 Refactoring

This version refactors the Stage 2 Java 17 console application to use layered architecture, repository interfaces, constructor injection, and SOLID-oriented responsibilities.

## Requirements

- JDK 17+
- Optional: Maven 3.8+

## Run

Linux / macOS:

```bash
bash run.sh
```

Windows PowerShell:

```powershell
.\run.ps1
```

## Run acceptance tests

Linux / macOS:

```bash
bash scripts/test.sh
```

Windows PowerShell:

```powershell
.\test.ps1
```

## Architecture

- `cli`: console input and output only.
- `service`: application use cases and business rules.
- `repository`: storage contracts and cross-layer abstractions.
- `store`: in-memory repository adapters and shared in-memory state.
- `security`: password-hashing abstraction and PBKDF2 implementation.
- `model`: domain entities and value types.

The services do not depend on `InMemoryDatabase` or any concrete repository class. `Main` is the composition root and injects repository interfaces through constructors.

## Repository result contract

- A missing record is represented by `Optional.empty()`.
- No matching records are represented by an empty `List`.
- Infrastructure/storage failure is represented by `DataAccessException`.
- These outcomes must not be conflated.

See:
- `docs/repository-contracts.md`
- `docs/layered-architecture.md`
- `docs/solid-refactoring.md`
- `docs/use-case-responsibilities.md`
- `docs/behavior-preservation.md`

## Important domain rules retained

- Usernames are trimmed and unique.
- Passwords require at least eight characters and are stored as PBKDF2 hashes with random salt.
- Each user can access only their own lists and tasks.
- A list can be deleted only when it contains no tasks, including completed tasks.
- Task title length is 1–80 characters after trimming; duplicate titles are allowed.
- Task priority is required.
- A due date is optional and, if supplied, must be today or later.
- New tasks start as pending.
- Completed tasks cannot be edited.
- An edit validates all new values before updating, so invalid edits are atomic.
- A task cannot be changed to its current status.
- Task deletion requires confirmation; cancellation leaves the task unchanged.
- Overdue tasks are pending tasks with a due date before today, sorted by due date and then ID.

## Git

Git history is intentionally not created in this archive. Create the repository and record commits/branches as the separate Git stage of the exam requires.
