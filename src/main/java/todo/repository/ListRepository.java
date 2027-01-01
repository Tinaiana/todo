package todo.repository;
import todo.model.TaskList;
import java.util.*;
public interface ListRepository {
    /** Empty means absent; failure throws DataAccessException. */
    Optional<TaskList> findById(long id);
    /** Immutable snapshot, empty if none; failure throws DataAccessException. */
    List<TaskList> findByOwner(long ownerId);
    /** Insert and allocate unique ID; failure throws DataAccessException. */
    TaskList insert(long ownerId,String name);
    /** Remove existing ID; absent ID or storage failure throws DataAccessException. */
    void delete(long id);
}
