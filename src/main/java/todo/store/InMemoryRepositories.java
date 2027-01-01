package todo.store;

import todo.repository.TaskRepository;
import todo.repository.TodoListRepository;
import todo.repository.UserRepository;

/** Composition root for the in-memory repository adapters. */
public record InMemoryRepositories(
        UserRepository users,
        TodoListRepository lists,
        TaskRepository tasks) {

    public static InMemoryRepositories create() {
        InMemoryDatabase database = new InMemoryDatabase();
        return new InMemoryRepositories(
                new InMemoryUserRepository(database),
                new InMemoryTodoListRepository(database),
                new InMemoryTaskRepository(database));
    }
}
