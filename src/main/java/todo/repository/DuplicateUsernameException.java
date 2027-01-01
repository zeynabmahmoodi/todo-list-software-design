package todo.repository;

/** Signals a uniqueness conflict when creating a user account. */
public final class DuplicateUsernameException extends RuntimeException {
    public DuplicateUsernameException(String username) {
        super("Username already exists: " + username);
    }
}
