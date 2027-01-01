package todo.repository;

/** Exposes the authenticated user's ID to application services without exposing login details. */
public interface CurrentUserProvider {
    long requireUserId();
}
