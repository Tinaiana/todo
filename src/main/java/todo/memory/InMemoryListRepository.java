package todo.memory;
import todo.model.TaskList;
import todo.repository.*;
import java.util.*;
public class InMemoryListRepository implements ListRepository {
    private final Map<Long,TaskList> data=new LinkedHashMap<>();
    private long next=1;
    public Optional<TaskList> findById(long id){return Optional.ofNullable(data.get(id));}
    public List<TaskList> findByOwner(long ownerId){return data.values().stream().filter(l->l.ownerId()==ownerId).toList();}
    public TaskList insert(long ownerId,String name){
        if(findByOwner(ownerId).stream().anyMatch(l->l.name().equals(name)))throw new DataAccessException("Duplicate list",null);
        TaskList l=new TaskList(next++,ownerId,name);data.put(l.id(),l);return l;
    }
    public void delete(long id){if(!data.containsKey(id))throw new DataAccessException("Missing list",null);data.remove(id);}
}
