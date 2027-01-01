package todo.model;

public enum TaskStatus {
    PENDING("انجام‌نشده"), COMPLETED("انجام‌شده");

    private final String persianLabel;

    TaskStatus(String persianLabel) {
        this.persianLabel = persianLabel;
    }

    public String persianLabel() {
        return persianLabel;
    }
}
