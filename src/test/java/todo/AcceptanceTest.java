package todo;

import todo.model.*;
import todo.service.*;
import todo.store.InMemoryRepositories;
import todo.repository.*;
import todo.security.Pbkdf2PasswordHasher;
import java.time.*;
import java.util.List;

public final class AcceptanceTest {
    private static int checks;
    private static void check(boolean condition, String label) {
        checks++;
        if (!condition) throw new AssertionError("FAILED: " + label);
    }
    private static void rejects(Runnable action, String label) {
        try { action.run(); }
        catch (RuleViolation ex) { checks++; return; }
        throw new AssertionError("Expected rejection: " + label);
    }
    public static void main(String[] args) {
        Clock clock = Clock.fixed(Instant.parse("2027-01-01T12:00:00Z"), ZoneOffset.UTC);
        InMemoryRepositories repositories = InMemoryRepositories.create();
        Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();
        AuthService auth = new AuthService(repositories.users(), hasher);
        TodoService service = new TodoService(repositories.lists(), repositories.tasks(), auth, clock);

        // US 1: registration, trimming, uniqueness, minimum password length and hashing.
        rejects(() -> auth.register("  ", "password123"), "blank username");
        rejects(() -> auth.register("alice", "short"), "short password");
        User alice = auth.register(" alice ", "password123");
        check(alice.username().equals("alice"), "username trimmed");
        check(!alice.passwordHash().equals("password123"), "password is hashed");
        check(hasher.matches("password123", alice.passwordHash()), "password hash verifies");
        rejects(() -> auth.register("alice", "password456"), "duplicate username");

        // US 2 and 3: failed login remains guest, logout blocks protected actions.
        rejects(() -> auth.login("alice", "incorrect"), "bad login");
        check(!auth.isLoggedIn(), "failed login remains guest");
        auth.login(" alice ", "password123");
        check(auth.isLoggedIn(), "successful login");

        // US 4-6: lists, empty-list display, duplicate names and deletion constraints.
        check(service.listSummaries().isEmpty(), "no lists initially");
        rejects(() -> service.createList(" "), "blank list name");
        rejects(() -> service.createList("x".repeat(41)), "long list name");
        TodoList list = service.createList(" Study ");
        check(list.name().equals("Study"), "list name trimmed");
        rejects(() -> service.createList("Study"), "duplicate list name for owner");
        check(service.listSummaries().get(0).remainingTasks() == 0, "empty list shows zero remaining");
        check(service.tasksInList(list.id()).isEmpty(), "empty task list can be viewed");

        // US 7-10: task creation, display, atomic edit and status changes.
        rejects(() -> service.addTask(list.id(), " ", Priority.LOW, null), "blank task title");
        rejects(() -> service.addTask(list.id(), "x".repeat(81), Priority.LOW, null), "long task title");
        rejects(() -> service.addTask(list.id(), "x", null, null), "missing priority");
        rejects(() -> service.addTask(list.id(), "x", Priority.LOW, LocalDate.now(clock).minusDays(1)), "past due date");
        Task first = service.addTask(list.id(), " Read ", Priority.HIGH, LocalDate.now(clock));
        Task second = service.addTask(list.id(), "Read", Priority.LOW, null);
        check(first.id() != second.id(), "unique task IDs");
        check(first.title().equals("Read"), "task title trimmed");
        check(first.status() == TaskStatus.PENDING, "new task pending");
        check(service.tasksInList(list.id()).size() == 2, "view tasks");
        check(service.listSummaries().get(0).remainingTasks() == 2, "remaining count includes pending tasks");
        rejects(() -> service.deleteList(list.id()), "cannot delete non-empty list including completed tasks");
        rejects(() -> service.editTask(first.id(), "Changed", Priority.MEDIUM, LocalDate.now(clock).minusDays(1)), "invalid edit rejected");
        check(service.tasksInList(list.id()).get(0).equals(first), "invalid edit is atomic");
        Task edited = service.editTask(first.id(), "Updated", Priority.MEDIUM, null);
        check(edited.title().equals("Updated") && edited.dueDate() == null, "edit and clear due date");
        service.changeStatus(first.id(), TaskStatus.COMPLETED);
        check(service.listSummaries().get(0).remainingTasks() == 1, "remaining count updated after completion");
        rejects(() -> service.deleteList(list.id()), "completed task also prevents list deletion");
        rejects(() -> service.changeStatus(first.id(), TaskStatus.COMPLETED), "same status rejected");
        rejects(() -> service.editTask(first.id(), "x", Priority.LOW, null), "completed task cannot be edited");
        service.changeStatus(first.id(), TaskStatus.PENDING);
        check(service.listSummaries().get(0).remainingTasks() == 2, "remaining count updated after reopening");

        // US 11: cancellation leaves task unchanged; confirmed deletion works in either status.
        check(!service.deleteTask(second.id(), false), "delete cancellation");
        check(service.tasksInList(list.id()).size() == 2, "cancel leaves task unchanged");
        service.deleteTask(first.id(), true);
        service.deleteTask(second.id(), true);
        service.deleteList(list.id());
        check(service.listSummaries().isEmpty(), "empty list deleted");

        // US 12: overdue includes only pending tasks with due date before today and sorted by date then ID.
        TodoList dates = service.createList("Dates");
        Task late1 = service.addTask(dates.id(), "late 1", Priority.LOW, LocalDate.now(clock));
        Task late2 = service.addTask(dates.id(), "late 2", Priority.HIGH, LocalDate.now(clock));
        Task later = service.addTask(dates.id(), "later overdue", Priority.MEDIUM, LocalDate.now(clock).plusDays(1));
        Task completed = service.addTask(dates.id(), "completed", Priority.LOW, LocalDate.now(clock));
        Task noDeadline = service.addTask(dates.id(), "no deadline", Priority.LOW, null);
        repositories.tasks().update(late1.withDetails(late1.title(), late1.priority(), LocalDate.now(clock).minusDays(2)));
        repositories.tasks().update(late2.withDetails(late2.title(), late2.priority(), LocalDate.now(clock).minusDays(2)));
        repositories.tasks().update(later.withDetails(later.title(), later.priority(), LocalDate.now(clock).minusDays(1)));
        service.changeStatus(completed.id(), TaskStatus.COMPLETED);
        List<OverdueTask> overdue = service.overdueTasks();
        check(overdue.size() == 3, "overdue filters completed and no-deadline tasks");
        check(overdue.get(0).task().id() == late1.id() && overdue.get(1).task().id() == late2.id(), "overdue tie sorted by ID");
        check(overdue.get(2).task().id() == later.id(), "overdue sorted by due date");
        check(overdue.get(0).listName().equals("Dates"), "overdue includes list name");

        // Ownership and logout protection.
        long foreignListId = dates.id();
        long foreignTaskId = late1.id();
        auth.logout();
        check(!auth.isLoggedIn(), "logout");
        rejects(() -> service.listSummaries(), "list operation requires login");
        rejects(() -> service.tasksInList(foreignListId), "task listing requires login");
        auth.register("bob", "password456");
        auth.login("bob", "password456");
        check(service.listSummaries().isEmpty(), "user sees only own lists");
        rejects(() -> service.tasksInList(foreignListId), "foreign list hidden as not found");
        rejects(() -> service.deleteTask(foreignTaskId, true), "foreign task hidden as not found");

        // Repository contract: absence is an empty Optional, not an infrastructure error.
        check(repositories.users().findById(999_999L).isEmpty(), "missing user is Optional.empty");
        check(repositories.lists().findAllByOwnerId(999_999L).isEmpty(), "no lists is an empty result");

        // Infrastructure errors remain distinguishable and are not converted to not-found.
        UserRepository failingUserRepository = new UserRepository() {
            @Override public java.util.Optional<User> findByUsername(String username) {
                throw new DataAccessException("simulated storage outage");
            }
            @Override public java.util.Optional<User> findById(long userId) {
                throw new DataAccessException("simulated storage outage");
            }
            @Override public User saveNew(String username, String passwordHash) {
                throw new DataAccessException("simulated storage outage");
            }
        };
        AuthService failingAuth = new AuthService(failingUserRepository, new Pbkdf2PasswordHasher());
        boolean storageErrorPropagated = false;
        try {
            failingAuth.login("nobody", "password123");
        } catch (DataAccessException expected) {
            storageErrorPropagated = true;
        }
        check(storageErrorPropagated, "data access failure is distinct from not found");

        System.out.println("PASS " + checks + " acceptance checks");
    }
}
