package todo.service;

import todo.model.*;
import todo.repository.CurrentUserProvider;
import todo.repository.TaskRepository;
import todo.repository.TodoListRepository;
import todo.repository.DataAccessException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

/** Application service for list and task use cases. */
public final class TodoService {
    private static final String NOT_FOUND = "مورد یافت نشد.";

    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUserProvider currentUser;
    private final Clock clock;

    public TodoService(TodoListRepository lists, TaskRepository tasks,
                       CurrentUserProvider currentUser, Clock clock) {
        this.lists = Objects.requireNonNull(lists);
        this.tasks = Objects.requireNonNull(tasks);
        this.currentUser = Objects.requireNonNull(currentUser);
        this.clock = Objects.requireNonNull(clock);
    }

    public TodoList createList(String rawName) {
        long ownerId = currentUser.requireUserId();
        String name = rawName == null ? "" : rawName.trim();
        int length = name.codePointCount(0, name.length());
        if (length < 1 || length > 40) {
            throw new RuleViolation("نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
        }
        if (lists.existsByOwnerIdAndName(ownerId, name)) {
            throw new RuleViolation("نام این فهرست تکراری است.");
        }
        return lists.saveNew(ownerId, name);
    }

    public List<ListSummary> listSummaries() {
        long ownerId = currentUser.requireUserId();
        List<ListSummary> result = new ArrayList<>();
        for (TodoList list : lists.findAllByOwnerId(ownerId)) {
            long remaining = tasks.findAllByListId(list.id()).stream()
                    .filter(task -> task.status() == TaskStatus.PENDING)
                    .count();
            result.add(new ListSummary(list.id(), list.name(), remaining));
        }
        return List.copyOf(result);
    }

    public void deleteList(long listId) {
        TodoList list = ownedList(listId);
        // Any task prevents deletion, including completed tasks.
        if (!tasks.findAllByListId(list.id()).isEmpty()) {
            throw new RuleViolation("فهرست خالی نیست و امکان حذف آن وجود ندارد.");
        }
        lists.deleteById(list.id());
    }

    public Task addTask(long listId, String rawTitle, Priority priority, LocalDate dueDate) {
        TodoList list = ownedList(listId);
        String title = normalizeTitle(rawTitle);
        validatePriority(priority);
        validateDueDate(dueDate);
        return tasks.saveNew(list.id(), title, priority, dueDate, TaskStatus.PENDING);
    }

    public List<Task> tasksInList(long listId) {
        TodoList list = ownedList(listId);
        return tasks.findAllByListId(list.id());
    }

    public Task editTask(long taskId, String rawTitle, Priority priority, LocalDate dueDate) {
        Task old = ownedTask(taskId);
        if (old.status() == TaskStatus.COMPLETED) {
            throw new RuleViolation("کار انجام‌شده قابل ویرایش نیست.");
        }

        // Validate every field before persistence: an invalid edit changes nothing.
        String title = normalizeTitle(rawTitle);
        validatePriority(priority);
        validateDueDate(dueDate);

        Task updated = old.withDetails(title, priority, dueDate);
        tasks.update(updated);
        return updated;
    }

    public Task changeStatus(long taskId, TaskStatus newStatus) {
        Task old = ownedTask(taskId);
        if (newStatus == null) {
            throw new RuleViolation("وضعیت نامعتبر است.");
        }
        if (old.status() == newStatus) {
            throw new RuleViolation("وضعیت انتخاب‌شده با وضعیت فعلی یکسان است.");
        }
        Task updated = old.withStatus(newStatus);
        tasks.update(updated);
        return updated;
    }

    public boolean deleteTask(long taskId, boolean confirmed) {
        Task task = ownedTask(taskId);
        if (!confirmed) {
            return false;
        }
        tasks.deleteById(task.id());
        return true;
    }

    public List<OverdueTask> overdueTasks() {
        long ownerId = currentUser.requireUserId();
        LocalDate today = LocalDate.now(clock);
        Map<Long, String> ownedListNames = new HashMap<>();
        for (TodoList list : lists.findAllByOwnerId(ownerId)) {
            ownedListNames.put(list.id(), list.name());
        }

        return tasks.findAll().stream()
                .filter(task -> ownedListNames.containsKey(task.listId()))
                .filter(task -> task.status() == TaskStatus.PENDING
                        && task.dueDate() != null
                        && task.dueDate().isBefore(today))
                .sorted(Comparator.comparing(Task::dueDate).thenComparingLong(Task::id))
                .map(task -> new OverdueTask(task, ownedListNames.get(task.listId())))
                .toList();
    }

    private TodoList ownedList(long listId) {
        long ownerId = currentUser.requireUserId();
        TodoList list = lists.findById(listId)
                .orElseThrow(() -> new RuleViolation(NOT_FOUND));
        if (list.ownerId() != ownerId) {
            throw new RuleViolation(NOT_FOUND);
        }
        return list;
    }

    private Task ownedTask(long taskId) {
        long ownerId = currentUser.requireUserId();
        Task task = tasks.findById(taskId)
                .orElseThrow(() -> new RuleViolation(NOT_FOUND));
        TodoList list = lists.findById(task.listId())
                .orElseThrow(() -> new RuleViolation(NOT_FOUND));
        if (list.ownerId() != ownerId) {
            throw new RuleViolation(NOT_FOUND);
        }
        return task;
    }

    private String normalizeTitle(String rawTitle) {
        String title = rawTitle == null ? "" : rawTitle.trim();
        int length = title.codePointCount(0, title.length());
        if (length < 1 || length > 80) {
            throw new RuleViolation("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        }
        return title;
    }

    private void validatePriority(Priority priority) {
        if (priority == null) {
            throw new RuleViolation("اولویت نامعتبر است.");
        }
    }

    private void validateDueDate(LocalDate dueDate) {
        if (dueDate != null && dueDate.isBefore(LocalDate.now(clock))) {
            throw new RuleViolation("مهلت باید امروز یا بعد از آن باشد.");
        }
    }
}
