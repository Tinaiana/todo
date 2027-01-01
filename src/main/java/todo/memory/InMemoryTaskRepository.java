package todo.memory;
import todo.model.*;
import todo.repository.*;
import java.time.LocalDate;
import java.util.*;
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long,Task> data=new LinkedHashMap<>();
    private long next=1;
    public Optional<Task> findById(long id){return Optional.ofNullable(data.get(id));}
    public List<Task> findByList(long listId){return data.values().stream().filter(t->t.listId()==listId).toList();}
    public Task insert(long listId,String title,Priority priority,LocalDate due){
        Task t=new Task(next++,listId,title,priority,due,Status.PENDING);data.put(t.id(),t);return t;
    }
    public void update(Task task){if(!data.containsKey(task.id()))throw new DataAccessException("Missing task",null);data.put(task.id(),task);}
    public void delete(long id){if(!data.containsKey(id))throw new DataAccessException("Missing task",null);data.remove(id);}
}
