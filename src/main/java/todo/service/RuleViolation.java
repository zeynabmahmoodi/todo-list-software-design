package todo.service;

public class RuleViolation extends RuntimeException {
    public RuleViolation(String message) { super(message); }
}
