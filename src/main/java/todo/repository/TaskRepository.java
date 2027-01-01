package todo.repository;

import todo.model.Task;
import todo.model.Priority;
import todo.model.TaskStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for tasks.
 *
 * Contract:
 * - findById returns Optional.empty() when no task has the ID.
 * - findAllByListId and findAll return an empty list when no records match.
 * - saveNew assigns a unique task ID and returns the stored task.
 * - update replaces an existing task; a missing task is a DataAccessException
 *   because it indicates an inconsistent update request after service validation.
 * - deleteById removes the task if present.
 * - infrastructure failures are reported with DataAccessException.
 */
public interface TaskRepository {
    Task saveNew(long listId, String title, Priority priority,
                 LocalDate dueDate, TaskStatus status);

    Optional<Task> findById(long taskId);

    List<Task> findAllByListId(long listId);

    List<Task> findAll();

    void update(Task task);

    void deleteById(long taskId);
}
