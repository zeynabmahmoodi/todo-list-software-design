package todo.service;

public final class RuleViolation extends RuntimeException {
    public RuleViolation(String message) {
        super(message);
    }
}
