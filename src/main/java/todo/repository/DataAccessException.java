package todo.repository;

/**
 * Signals an infrastructure/storage failure.
 * This is deliberately different from an empty search result:
 * absence is represented by Optional.empty() or an empty List.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
