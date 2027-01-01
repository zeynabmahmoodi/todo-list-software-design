package todo.security;

/** Abstraction for password hashing and verification. */
public interface PasswordHasher {
    String hash(String password);

    boolean matches(String password, String encodedHash);
}
