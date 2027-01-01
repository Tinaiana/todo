package todo.service;
import todo.model.*;
import todo.repository.*;
public class Ownership {
    private final AuthService auth;
    private final ListRepository lists;
    private final TaskRepository tasks;
    public Ownership(AuthService auth,ListRepository lists,TaskRepository tasks){this.auth=auth;this.lists=lists;this.tasks=tasks;}
    public TaskList list(long id){
        long user=auth.requireUser();
        return lists.findById(id).filter(l->l.ownerId()==user).orElseThrow(Ownership::notFound);
    }
    public Task task(long id){
        auth.requireUser();Task t=tasks.findById(id).orElseThrow(Ownership::notFound);list(t.listId());return t;
    }
    private static RuleViolation notFound(){return new RuleViolation("مورد یافت نشد (Item not found).");}
}
