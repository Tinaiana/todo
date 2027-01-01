package todo.service;
import todo.model.*;
import java.time.LocalDate;
import java.util.List;
/** Application facade; CLI is independent of persistence and service wiring. */
public class TodoService {
    private final AuthService auth;
    private final ListService lists;
    private final TaskService tasks;
    public TodoService(AuthService auth,ListService lists,TaskService tasks){this.auth=auth;this.lists=lists;this.tasks=tasks;}
    public boolean loggedIn(){return auth.loggedIn();}
    public void register(String username,String password){auth.register(username,password);}
    public void login(String username,String password){auth.login(username,password);}
    public void logout(){auth.logout();}
    public long createList(String name){return lists.createList(name);}
    public List<ListView> viewLists(){return lists.viewLists();}
    public void deleteList(long id){lists.deleteList(id);}
    public long addTask(long listId,String title,Priority priority,LocalDate due){return tasks.addTask(listId,title,priority,due);}
    public List<Task> viewTasks(long listId){return tasks.viewTasks(listId);}
    public Task taskDetails(long id){return tasks.taskDetails(id);}
    public void editTask(long id,String title,Priority priority,LocalDate due){tasks.editTask(id,title,priority,due);}
    public void changeStatus(long id,Status status){tasks.changeStatus(id,status);}
    public boolean deleteTask(long id,boolean confirmed){return tasks.deleteTask(id,confirmed);}
    public List<OverdueView> overdue(){return tasks.overdue();}
}
