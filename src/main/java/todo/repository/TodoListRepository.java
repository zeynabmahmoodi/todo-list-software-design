package todo.repository;

import todo.model.TodoList;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for todo lists.
 *
 * Contract:
 * - findById returns Optional.empty() when the ID does not exist.
 * - findAllByOwnerId returns an empty list when the owner has no lists.
 * - existsByOwnerIdAndName checks exact, case-sensitive stored names.
 * - deleteById removes the list if present; domain rules (e.g. empty-list rule)
 *   are enforced by the service before this method is called.
 * - infrastructure failures are reported with DataAccessException.
 */
public interface TodoListRepository {
    TodoList saveNew(long ownerId, String name);

    Optional<TodoList> findById(long listId);

    List<TodoList> findAllByOwnerId(long ownerId);

    boolean existsByOwnerIdAndName(long ownerId, String name);

    void deleteById(long listId);
}
