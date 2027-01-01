package todo;
import todo.memory.*;
import todo.repository.*;
import todo.service.*;
import java.time.Clock;
/** Composition root; the only production class that selects repositories. */
public class AppFactory {
    public static TodoService inMemory(Clock clock){
        return create(new InMemoryAccountRepository(),new InMemoryListRepository(),new InMemoryTaskRepository(),clock);
    }
    public static TodoService create(AccountRepository accounts,ListRepository lists,TaskRepository tasks,Clock clock){
        AuthService auth=new AuthService(accounts,new PasswordHasher());
        Ownership owner=new Ownership(auth,lists,tasks);
        return new TodoService(auth,new ListService(auth,owner,lists,tasks),new TaskService(auth,owner,lists,tasks,clock));
    }
}
