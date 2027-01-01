package todo.service;
import todo.model.*;
import java.time.*;
import java.util.*;
public class TodoService {
    private final Map<Long, Account> accounts = new LinkedHashMap<>();
    private final Map<Long, TaskList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextAccount=1, nextList=1, nextTask=1;
    private final PasswordHasher hasher = new PasswordHasher();
    private final Clock clock;
    private Long current;
    public TodoService(Clock clock) { this.clock=clock; }
    public boolean loggedIn() { return current != null; }
    public void register(String username, String password) {
        String name = username == null ? "" : username.strip();
        if (name.isEmpty() || password == null || password.codePointCount(0,password.length()) < 8)
            throw new RuleViolation("Username required; password must have at least 8 characters.");
        if (accounts.values().stream().anyMatch(a -> a.username().equals(name)))
            throw new RuleViolation("Username already exists.");
        accounts.put(nextAccount, new Account(nextAccount++,name,hasher.hash(password)));
    }
    public void login(String username, String password) {
        if (loggedIn()) throw new RuleViolation("Log out first.");
        String name = username == null ? "" : username.strip();
        Account a = accounts.values().stream().filter(x -> x.username().equals(name)).findFirst().orElse(null);
        if (a == null || !hasher.matches(password,a.passwordHash())) throw new RuleViolation("Invalid username or password.");
        current = a.id();
    }
    public void logout() { requireUser(); current=null; }
    private long requireUser() {
        if (current == null) throw new RuleViolation("Login required.");
        return current;
    }
    private TaskList ownedList(long id) {
        long user=requireUser(); TaskList l=lists.get(id);
        if (l==null || l.ownerId()!=user) throw new RuleViolation("مورد یافت نشد (Item not found).");
        return l;
    }
    private Task ownedTask(long id) {
        requireUser(); Task t=tasks.get(id);
        if (t==null) throw new RuleViolation("مورد یافت نشد (Item not found).");
        ownedList(t.listId()); return t;
    }
    private String checked(String value, int limit, String label) {
        String s=value==null?"":value.strip();
        if (s.isEmpty() || s.codePointCount(0,s.length())>limit)
            throw new RuleViolation(label+" must be 1-"+limit+" characters.");
        return s;
    }
    private void validateDetails(Priority priority, LocalDate due) {
        if (priority==null) throw new RuleViolation("Invalid priority.");
        if (due!=null && due.isBefore(LocalDate.now(clock))) throw new RuleViolation("Deadline must be today or later.");
    }
    public long createList(String name) {
        long user=requireUser(); String n=checked(name,40,"List name");
        if (lists.values().stream().anyMatch(l -> l.ownerId()==user && l.name().equals(n)))
            throw new RuleViolation("List name already exists.");
        long id=nextList++; lists.put(id,new TaskList(id,user,n)); return id;
    }
    public List<ListView> viewLists() {
        long user=requireUser();
        return lists.values().stream().filter(l -> l.ownerId()==user)
            .map(l -> new ListView(l.id(),l.name(),tasks.values().stream()
                .filter(t -> t.listId()==l.id() && t.status()==Status.PENDING).count())).toList();
    }
    public void deleteList(long id) {
        ownedList(id);
        if (tasks.values().stream().anyMatch(t -> t.listId()==id)) throw new RuleViolation("List is not empty.");
        lists.remove(id);
    }
    public long addTask(long listId,String title,Priority priority,LocalDate due) {
        ownedList(listId); String n=checked(title,80,"Title"); validateDetails(priority,due);
        long id=nextTask++; tasks.put(id,new Task(id,listId,n,priority,due,Status.PENDING)); return id;
    }
    public List<Task> viewTasks(long listId) {
        ownedList(listId); return tasks.values().stream().filter(t -> t.listId()==listId).toList();
    }
    public void editTask(long id,String title,Priority priority,LocalDate due) {
        Task t=ownedTask(id);
        if(t.status()==Status.DONE) throw new RuleViolation("Completed tasks cannot be edited.");
        String n=checked(title,80,"Title"); validateDetails(priority,due);
        tasks.put(id,t.withDetails(n,priority,due));
    }
    public void changeStatus(long id,Status status) {
        Task t=ownedTask(id);
        if(status==null || status==t.status()) throw new RuleViolation("Invalid or unchanged status.");
        tasks.put(id,t.withStatus(status));
    }
    public boolean deleteTask(long id,boolean confirmed) {
        ownedTask(id); if(!confirmed)return false; tasks.remove(id); return true;
    }
    public Task taskDetails(long id) { return ownedTask(id); }
    public List<OverdueView> overdue() {
        long user=requireUser(); LocalDate today=LocalDate.now(clock);
        return tasks.values().stream().filter(t -> lists.get(t.listId()).ownerId()==user)
            .filter(t -> t.status()==Status.PENDING && t.due()!=null && t.due().isBefore(today))
            .sorted(Comparator.comparing(Task::due).thenComparingLong(Task::id))
            .map(t -> new OverdueView(t, lists.get(t.listId()).name())).toList();
    }
}
