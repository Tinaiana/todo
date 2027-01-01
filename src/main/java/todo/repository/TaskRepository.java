package todo.repository;
import todo.model.*;
import java.time.LocalDate;
import java.util.*;
public interface TaskRepository {
    /** Empty means absent; failure throws DataAccessException. */
    Optional<Task> findById(long id);
    /** Immutable snapshot, empty if none; failure throws DataAccessException. */
    List<Task> findByList(long listId);
    /** Insert pending task with fresh ID; failure throws DataAccessException. */
    Task insert(long listId,String title,Priority priority,LocalDate due);
    /** Replace an existing task as one operation; absent ID or failure throws DataAccessException. */
    void update(Task task);
    /** Remove existing ID; absent ID or failure throws DataAccessException. */
    void delete(long id);
}
