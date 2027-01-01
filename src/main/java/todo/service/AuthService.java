package todo.service;

import todo.model.User;
import todo.store.InMemoryDatabase;
import java.util.OptionalLong;

public final class AuthService {
    private final InMemoryDatabase database;
    private final PasswordHasher hasher;
    private Long currentUserId;

    public AuthService(InMemoryDatabase database, PasswordHasher hasher) {
        this.database = database;
        this.hasher = hasher;
    }

    public User register(String rawUsername, String password) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        if (username.isEmpty()) throw new RuleViolation("نام کاربری الزامی است.");
        if (password == null || password.codePointCount(0, password.length()) < 8)
            throw new RuleViolation("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        if (database.userByUsername(username).isPresent())
            throw new RuleViolation("این نام کاربری قبلاً ثبت شده است.");
        return database.createUser(username, hasher.hash(password));
    }

    public void login(String rawUsername, String password) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        User user = database.userByUsername(username)
                .orElseThrow(() -> new RuleViolation("نام کاربری یا رمز عبور نادرست است."));
        if (!hasher.matches(password == null ? "" : password, user.passwordHash()))
            throw new RuleViolation("نام کاربری یا رمز عبور نادرست است.");
        currentUserId = user.id();
    }

    public void logout() {
        requireLogin();
        currentUserId = null;
    }

    public boolean isLoggedIn() { return currentUserId != null; }

    public long requireLogin() {
        if (currentUserId == null) throw new RuleViolation("ابتدا وارد حساب شوید.");
        return currentUserId;
    }

    public OptionalLong currentUserId() {
        return currentUserId == null ? OptionalLong.empty() : OptionalLong.of(currentUserId);
    }
}
