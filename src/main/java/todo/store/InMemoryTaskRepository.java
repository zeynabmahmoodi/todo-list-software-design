package todo.store;

import todo.model.Task;
import todo.model.Priority;
import todo.model.TaskStatus;
import todo.repository.DataAccessException;
import todo.repository.TaskRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public final class InMemoryTaskRepository implements TaskRepository {
    private final InMemoryDatabase database;

    InMemoryTaskRepository(InMemoryDatabase database) {
        this.database = database;
    }

    @Override
    public synchronized Task saveNew(long listId, String title, Priority priority,
                                     LocalDate dueDate, TaskStatus status) {
        Task task = new Task(database.nextTaskId++, listId, title, priority, dueDate, status);
        database.tasks.put(task.id(), task);
        return task;
    }

    @Override
    public synchronized Optional<Task> findById(long taskId) {
        return Optional.ofNullable(database.tasks.get(taskId));
    }

    @Override
    public synchronized List<Task> findAllByListId(long listId) {
        return database.tasks.values().stream()
                .filter(task -> task.listId() == listId)
                .toList();
    }

    @Override
    public synchronized List<Task> findAll() {
        return List.copyOf(database.tasks.values());
    }

    @Override
    public synchronized void update(Task task) {
        if (!database.tasks.containsKey(task.id())) {
            throw new DataAccessException("Cannot update missing task ID " + task.id());
        }
        database.tasks.put(task.id(), task);
    }

    @Override
    public synchronized void deleteById(long taskId) {
        database.tasks.remove(taskId);
    }
}
