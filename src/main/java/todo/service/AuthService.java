package todo.service;

import todo.model.User;
import todo.repository.CurrentUserProvider;
import todo.repository.DuplicateUsernameException;
import todo.repository.UserRepository;
import todo.security.PasswordHasher;

/** Application service for registration, login and logout. */
public final class AuthService implements CurrentUserProvider {
    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private Long currentUserId;

    public AuthService(UserRepository users, PasswordHasher passwordHasher) {
        this.users = users;
        this.passwordHasher = passwordHasher;
    }

    public User register(String rawUsername, String password) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        if (username.isEmpty()) {
            throw new RuleViolation("نام کاربری الزامی است.");
        }
        if (password == null || password.codePointCount(0, password.length()) < 8) {
            throw new RuleViolation("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
        if (users.findByUsername(username).isPresent()) {
            throw new RuleViolation("این نام کاربری قبلاً ثبت شده است.");
        }
        try {
            return users.saveNew(username, passwordHasher.hash(password));
        } catch (DuplicateUsernameException ex) {
            // Protects uniqueness even if another request creates the same username concurrently.
            throw new RuleViolation("این نام کاربری قبلاً ثبت شده است.");
        }
    }

    public void login(String rawUsername, String password) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        User user = users.findByUsername(username)
                .orElseThrow(() -> new RuleViolation("نام کاربری یا رمز عبور نادرست است."));
        if (!passwordHasher.matches(password == null ? "" : password, user.passwordHash())) {
            throw new RuleViolation("نام کاربری یا رمز عبور نادرست است.");
        }
        currentUserId = user.id();
    }

    public void logout() {
        requireUserId();
        currentUserId = null;
    }

    public boolean isLoggedIn() {
        return currentUserId != null;
    }

    @Override
    public long requireUserId() {
        if (currentUserId == null) {
            throw new RuleViolation("ابتدا وارد حساب شوید.");
        }
        return currentUserId;
    }
}
