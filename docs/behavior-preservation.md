# Behavior preservation: Stage 2 vs Stage 3

The Stage 3 acceptance suite is derived from the Stage 2 acceptance suite. The storage access path changes, but the use-case rules and user-visible behavior are retained.

| Behavior | Stage 2 path | Stage 3 path | Expected behavior |
|---|---|---|---|
| Registration | AuthService -> InMemoryDatabase | AuthService -> UserRepository | Same validation, unique username and password hash |
| Login/logout | AuthService -> InMemoryDatabase | AuthService -> UserRepository | Same success/failure and session behavior |
| User isolation | TodoService -> InMemoryDatabase | TodoService -> list/task repositories | Foreign IDs remain hidden as not found |
| List rules | TodoService -> InMemoryDatabase | TodoService -> TodoListRepository + TaskRepository | Same name constraints and empty-only deletion |
| Task rules | TodoService -> InMemoryDatabase | TodoService -> TaskRepository | Same validation, status and atomic edit behavior |
| Overdue tasks | Direct database queries | Repository query results + service filtering | Same filter and ordering |
| Storage absence/failure | Not explicitly separated | Optional/empty results vs DataAccessException | Missing records differ from storage failures |

Run `bash scripts/test.sh` or `.	est.ps1` to execute the acceptance checks.
