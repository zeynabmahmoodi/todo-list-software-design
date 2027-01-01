package todo.store;

import todo.model.Task;
import todo.model.TodoList;
import todo.model.User;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shared in-memory state. It is an infrastructure detail and is not referenced
 * by application services or the CLI.
 */
final class InMemoryDatabase {
    final Map<Long, User> users = new LinkedHashMap<>();
    final Map<Long, TodoList> lists = new LinkedHashMap<>();
    final Map<Long, Task> tasks = new LinkedHashMap<>();

    long nextUserId = 1;
    long nextListId = 1;
    long nextTaskId = 1;
}
