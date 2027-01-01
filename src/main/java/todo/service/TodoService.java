package todo.service;

import todo.model.*;
import todo.store.InMemoryDatabase;
import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

/** Initial application service for list and task use cases. */
public final class TodoService {
    private static final String NOT_FOUND = "مورد یافت نشد.";
    private final InMemoryDatabase database;
    private final AuthService auth;
    private final Clock clock;

    public TodoService(InMemoryDatabase database, AuthService auth, Clock clock) {
        this.database = database;
        this.auth = auth;
        this.clock = clock;
    }

    public TodoList createList(String rawName) {
        long ownerId = auth.requireLogin();
        String name = rawName == null ? "" : rawName.trim();
        int length = name.codePointCount(0, name.length());
        if (length < 1 || length > 40) throw new RuleViolation("نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
        boolean duplicate = database.listsForUser(ownerId).stream().anyMatch(l -> l.name().equals(name));
        if (duplicate) throw new RuleViolation("نام این فهرست تکراری است.");
        return database.createList(ownerId, name);
    }

    public List<ListSummary> listSummaries() {
        long ownerId = auth.requireLogin();
        List<ListSummary> result = new ArrayList<>();
        for (TodoList list : database.listsForUser(ownerId)) {
            long remaining = database.tasksForList(list.id()).stream()
                    .filter(t -> t.status() == TaskStatus.PENDING).count();
            result.add(new ListSummary(list.id(), list.name(), remaining));
        }
        return List.copyOf(result);
    }

    public void deleteList(long listId) {
        TodoList list = ownedList(listId);
        if (!database.tasksForList(list.id()).isEmpty())
            throw new RuleViolation("فهرست خالی نیست و امکان حذف آن وجود ندارد.");
        database.deleteList(list.id());
    }

    public Task addTask(long listId, String rawTitle, Priority priority, LocalDate dueDate) {
        TodoList list = ownedList(listId);
        String title = normalizeTitle(rawTitle);
        validatePriority(priority);
        validateDueDate(dueDate);
        return database.createTask(list.id(), title, priority, dueDate, TaskStatus.PENDING);
    }

    public List<Task> tasksInList(long listId) {
        TodoList list = ownedList(listId);
        return database.tasksForList(list.id());
    }

    public Task editTask(long taskId, String rawTitle, Priority priority, LocalDate dueDate) {
        Task old = ownedTask(taskId);
        if (old.status() == TaskStatus.COMPLETED)
            throw new RuleViolation("کار انجام‌شده قابل ویرایش نیست.");
        // Validate every new value before mutating storage (atomic edit).
        String title = normalizeTitle(rawTitle);
        validatePriority(priority);
        validateDueDate(dueDate);
        Task updated = old.withDetails(title, priority, dueDate);
        database.replaceTask(updated);
        return updated;
    }

    public Task changeStatus(long taskId, TaskStatus newStatus) {
        Task old = ownedTask(taskId);
        if (newStatus == null) throw new RuleViolation("وضعیت نامعتبر است.");
        if (old.status() == newStatus)
            throw new RuleViolation("وضعیت انتخاب‌شده با وضعیت فعلی یکسان است.");
        Task updated = old.withStatus(newStatus);
        database.replaceTask(updated);
        return updated;
    }

    public boolean deleteTask(long taskId, boolean confirmed) {
        Task task = ownedTask(taskId);
        if (!confirmed) return false;
        database.deleteTask(task.id());
        return true;
    }

    public List<OverdueTask> overdueTasks() {
        long ownerId = auth.requireLogin();
        LocalDate today = LocalDate.now(clock);
        Map<Long, String> names = new HashMap<>();
        for (TodoList list : database.listsForUser(ownerId)) names.put(list.id(), list.name());
        return database.allTasks().stream()
                .filter(t -> names.containsKey(t.listId()))
                .filter(t -> t.status() == TaskStatus.PENDING && t.dueDate() != null && t.dueDate().isBefore(today))
                .sorted(Comparator.comparing(Task::dueDate).thenComparingLong(Task::id))
                .map(t -> new OverdueTask(t, names.get(t.listId())))
                .toList();
    }

    private TodoList ownedList(long id) {
        long ownerId = auth.requireLogin();
        TodoList list = database.listById(id).orElseThrow(() -> new RuleViolation(NOT_FOUND));
        if (list.ownerId() != ownerId) throw new RuleViolation(NOT_FOUND);
        return list;
    }

    private Task ownedTask(long id) {
        long ownerId = auth.requireLogin();
        Task task = database.taskById(id).orElseThrow(() -> new RuleViolation(NOT_FOUND));
        TodoList list = database.listById(task.listId()).orElseThrow(() -> new RuleViolation(NOT_FOUND));
        if (list.ownerId() != ownerId) throw new RuleViolation(NOT_FOUND);
        return task;
    }

    private String normalizeTitle(String rawTitle) {
        String title = rawTitle == null ? "" : rawTitle.trim();
        int length = title.codePointCount(0, title.length());
        if (length < 1 || length > 80) throw new RuleViolation("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        return title;
    }

    private void validatePriority(Priority priority) {
        if (priority == null) throw new RuleViolation("اولویت نامعتبر است.");
    }

    private void validateDueDate(LocalDate dueDate) {
        if (dueDate != null && dueDate.isBefore(LocalDate.now(clock)))
            throw new RuleViolation("مهلت باید امروز یا بعد از آن باشد.");
    }
}
