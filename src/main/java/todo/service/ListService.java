package todo.service;
import todo.model.*;
import todo.repository.*;
import java.util.List;
public class ListService {
    private final AuthService auth;
    private final Ownership ownership;
    private final ListRepository lists;
    private final TaskRepository tasks;
    public ListService(AuthService auth,Ownership ownership,ListRepository lists,TaskRepository tasks){
        this.auth=auth;this.ownership=ownership;this.lists=lists;this.tasks=tasks;
    }
    public long createList(String name){
        long user=auth.requireUser();String n=Validation.checked(name,40,"List name");
        if(lists.findByOwner(user).stream().anyMatch(l->l.name().equals(n)))throw new RuleViolation("List name already exists.");
        return lists.insert(user,n).id();
    }
    public List<ListView> viewLists(){
        return lists.findByOwner(auth.requireUser()).stream().map(l->new ListView(l.id(),l.name(),
            tasks.findByList(l.id()).stream().filter(t->t.status()==Status.PENDING).count())).toList();
    }
    public void deleteList(long id){
        ownership.list(id);if(!tasks.findByList(id).isEmpty())throw new RuleViolation("List is not empty.");lists.delete(id);
    }
}
