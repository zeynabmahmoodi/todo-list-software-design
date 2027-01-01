package todo.model;

import java.time.LocalDate;

public record Task(long id, long listId, String title, Priority priority,
                   LocalDate dueDate, TaskStatus status) {
    public Task withDetails(String newTitle, Priority newPriority, LocalDate newDueDate) {
        return new Task(id, listId, newTitle, newPriority, newDueDate, status);
    }

    public Task withStatus(TaskStatus newStatus) {
        return new Task(id, listId, title, priority, dueDate, newStatus);
    }
}
