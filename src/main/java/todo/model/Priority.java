package todo.model;

public enum Priority {
    LOW("کم"), MEDIUM("متوسط"), HIGH("زیاد");

    private final String persianLabel;

    Priority(String persianLabel) {
        this.persianLabel = persianLabel;
    }

    public String persianLabel() {
        return persianLabel;
    }
}
