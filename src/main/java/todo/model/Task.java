package todo.model;
import java.time.LocalDate;
public record Task(long id, long listId, String title, Priority priority, LocalDate due, Status status) {
    public Task withDetails(String title, Priority priority, LocalDate due) {
        return new Task(id, listId, title, priority, due, status);
    }
    public Task withStatus(Status status) {
        return new Task(id, listId, title, priority, due, status);
    }
}
