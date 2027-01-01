package todo.store;

import todo.model.*;
import java.util.*;

/** Simple in-memory storage used by the initial implementation. */
public final class InMemoryDatabase {
    private final Map<Long, User> users = new LinkedHashMap<>();
    private final Map<Long, TodoList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextUserId = 1;
    private long nextListId = 1;
    private long nextTaskId = 1;

    public synchronized User createUser(String username, String passwordHash) {
        User user = new User(nextUserId++, username, passwordHash);
        users.put(user.id(), user);
        return user;
    }
    public synchronized Optional<User> userByUsername(String username) {
        return users.values().stream().filter(u -> u.username().equals(username)).findFirst();
    }
    public synchronized Optional<User> userById(long id) { return Optional.ofNullable(users.get(id)); }
    public synchronized List<User> users() { return List.copyOf(users.values()); }

    public synchronized TodoList createList(long ownerId, String name) {
        TodoList list = new TodoList(nextListId++, ownerId, name);
        lists.put(list.id(), list);
        return list;
    }
    public synchronized Optional<TodoList> listById(long id) { return Optional.ofNullable(lists.get(id)); }
    public synchronized List<TodoList> listsForUser(long ownerId) {
        return lists.values().stream().filter(l -> l.ownerId() == ownerId).toList();
    }
    public synchronized void deleteList(long id) { lists.remove(id); }

    public synchronized Task createTask(long listId, String title, Priority priority,
                                        java.time.LocalDate dueDate, TaskStatus status) {
        Task task = new Task(nextTaskId++, listId, title, priority, dueDate, status);
        tasks.put(task.id(), task);
        return task;
    }
    public synchronized Optional<Task> taskById(long id) { return Optional.ofNullable(tasks.get(id)); }
    public synchronized List<Task> tasksForList(long listId) {
        return tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }
    public synchronized List<Task> allTasks() { return List.copyOf(tasks.values()); }
    public synchronized void replaceTask(Task task) { tasks.put(task.id(), task); }
    public synchronized void deleteTask(long id) { tasks.remove(id); }
}
