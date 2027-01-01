package todo.service;
import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;
public class TaskService {
    private final AuthService auth;
    private final Ownership ownership;
    private final ListRepository lists;
    private final TaskRepository tasks;
    private final Clock clock;
    public TaskService(AuthService auth,Ownership ownership,ListRepository lists,TaskRepository tasks,Clock clock){
        this.auth=auth;this.ownership=ownership;this.lists=lists;this.tasks=tasks;this.clock=clock;
    }
    public long addTask(long listId,String title,Priority priority,LocalDate due){
        ownership.list(listId);String n=Validation.checked(title,80,"Title");Validation.details(priority,due,LocalDate.now(clock));
        return tasks.insert(listId,n,priority,due).id();
    }
    public List<Task> viewTasks(long listId){ownership.list(listId);return tasks.findByList(listId);}
    public Task taskDetails(long id){return ownership.task(id);}
    public void editTask(long id,String title,Priority priority,LocalDate due){
        Task t=ownership.task(id);
        if(t.status()==Status.DONE)throw new RuleViolation("Completed tasks cannot be edited.");
        String n=Validation.checked(title,80,"Title");
        // An unchanged overdue deadline is not a new deadline.
        Validation.details(priority,Objects.equals(due,t.due())?null:due,LocalDate.now(clock));
        tasks.update(t.withDetails(n,priority,due));
    }
    public void changeStatus(long id,Status status){
        Task t=ownership.task(id);
        if(status==null||status==t.status())throw new RuleViolation("Invalid or unchanged status.");
        tasks.update(t.withStatus(status));
    }
    public boolean deleteTask(long id,boolean confirmed){ownership.task(id);if(!confirmed)return false;tasks.delete(id);return true;}
    public List<OverdueView> overdue(){
        LocalDate today=LocalDate.now(clock);
        return lists.findByOwner(auth.requireUser()).stream()
            .flatMap(l->tasks.findByList(l.id()).stream().filter(t->t.status()==Status.PENDING&&t.due()!=null&&t.due().isBefore(today))
                .map(t->new OverdueView(t,l.name())))
            .sorted(Comparator.comparing((OverdueView v)->v.task().due()).thenComparingLong(v->v.task().id())).toList();
    }
}
