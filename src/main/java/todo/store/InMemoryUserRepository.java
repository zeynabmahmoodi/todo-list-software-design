package todo.store;

import todo.model.User;
import todo.repository.DuplicateUsernameException;
import todo.repository.UserRepository;
import java.util.Optional;

public final class InMemoryUserRepository implements UserRepository {
    private final InMemoryDatabase database;

    InMemoryUserRepository(InMemoryDatabase database) {
        this.database = database;
    }

    @Override
    public synchronized Optional<User> findByUsername(String username) {
        return database.users.values().stream()
                .filter(user -> user.username().equals(username))
                .findFirst();
    }

    @Override
    public synchronized Optional<User> findById(long userId) {
        return Optional.ofNullable(database.users.get(userId));
    }

    @Override
    public synchronized User saveNew(String username, String passwordHash) {
        boolean exists = database.users.values().stream()
                .anyMatch(user -> user.username().equals(username));
        if (exists) {
            throw new DuplicateUsernameException(username);
        }
        User user = new User(database.nextUserId++, username, passwordHash);
        database.users.put(user.id(), user);
        return user;
    }
}
