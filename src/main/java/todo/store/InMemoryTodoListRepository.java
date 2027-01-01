package todo.store;

import todo.model.TodoList;
import todo.repository.TodoListRepository;
import java.util.List;
import java.util.Optional;

public final class InMemoryTodoListRepository implements TodoListRepository {
    private final InMemoryDatabase database;

    InMemoryTodoListRepository(InMemoryDatabase database) {
        this.database = database;
    }

    @Override
    public synchronized TodoList saveNew(long ownerId, String name) {
        TodoList list = new TodoList(database.nextListId++, ownerId, name);
        database.lists.put(list.id(), list);
        return list;
    }

    @Override
    public synchronized Optional<TodoList> findById(long listId) {
        return Optional.ofNullable(database.lists.get(listId));
    }

    @Override
    public synchronized List<TodoList> findAllByOwnerId(long ownerId) {
        return database.lists.values().stream()
                .filter(list -> list.ownerId() == ownerId)
                .toList();
    }

    @Override
    public synchronized boolean existsByOwnerIdAndName(long ownerId, String name) {
        return database.lists.values().stream()
                .anyMatch(list -> list.ownerId() == ownerId && list.name().equals(name));
    }

    @Override
    public synchronized void deleteById(long listId) {
        database.lists.remove(listId);
    }
}
