package todo.repository;

import todo.model.User;
import java.util.Optional;

/**
 * Persistence contract for users.
 *
 * Contract:
 * - findByUsername returns Optional.empty() when no user matches.
 * - saveNew creates and returns a user with a repository-assigned unique ID.
 * - saveNew throws DuplicateUsernameException when the normalized username exists.
 * - infrastructure failures are reported with DataAccessException, never as "not found".
 */
public interface UserRepository {
    Optional<User> findByUsername(String username);

    Optional<User> findById(long userId);

    User saveNew(String username, String passwordHash);
}
