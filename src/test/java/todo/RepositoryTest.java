package todo;
import todo.model.*;
import todo.repository.*;
import todo.memory.*;
import todo.service.*;
import java.time.Clock;
import java.util.Optional;
public class RepositoryTest {
    static int count;
    static void check(String name,boolean ok){if(!ok)throw new AssertionError(name);count++;System.out.println("PASS "+name);}
    public static void main(String[] args){
        var accounts=new InMemoryAccountRepository();
        var lists=new InMemoryListRepository();
        var tasks=new InMemoryTaskRepository();
        var service=AppFactory.create(accounts,lists,tasks,Clock.systemDefaultZone());
        check("Missing account is empty",accounts.findByUsername("unknown").isEmpty());
        check("Missing list is empty",lists.findById(1).isEmpty());
        check("Missing task is empty",tasks.findById(1).isEmpty());
        check("Empty collections are empty",lists.findByOwner(1).isEmpty()&&tasks.findByList(1).isEmpty());
        service.register("test","password1");
        var a=accounts.findByUsername("test").orElseThrow();
        check("Real repository stores only hash",!a.passwordHash().contains("password1")&&new PasswordHasher().matches("password1",a.passwordHash()));
        AccountRepository failing=new AccountRepository(){
            public Optional<Account> findByUsername(String s){throw new DataAccessException("offline",null);}
            public Account insert(String s,String h){throw new AssertionError("should not insert");}
        };
        var broken=AppFactory.create(failing,lists,tasks,Clock.systemDefaultZone());
        try{broken.login("test","password1");throw new AssertionError("expected access failure");}
        catch(DataAccessException ex){check("Storage failure differs from missing login",!broken.loggedIn());}
        try{tasks.delete(1);throw new AssertionError("expected access failure");}
        catch(DataAccessException ex){check("Missing mutation raises data access failure",true);}
        BehaviorTest.MutableClock clock=new BehaviorTest.MutableClock();
        var dated=AppFactory.inMemory(clock);
        dated.register("owner","password1");dated.login("owner","password1");
        long list=dated.createList("Study");var due=clock.today;long task=dated.addTask(list,"Original",Priority.LOW,due);
        clock.today=due.plusDays(1);dated.editTask(task,"Revised",Priority.HIGH,due);
        check("Edit overdue task while keeping original deadline",dated.taskDetails(task).title().equals("Revised")&&dated.taskDetails(task).due().equals(due));
        System.out.println("TOTAL: "+count+" passed");
    }
}
