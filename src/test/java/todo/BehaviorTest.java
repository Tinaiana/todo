package todo;
import todo.model.*;
import todo.service.*;
import java.time.*;
import java.util.*;
public class BehaviorTest {
    static int count;
    static class MutableClock extends Clock {
        LocalDate today=LocalDate.of(2030,1,10);
        public ZoneId getZone(){return ZoneOffset.UTC;}
        public Clock withZone(ZoneId zone){return this;}
        public Instant instant(){return today.atStartOfDay(ZoneOffset.UTC).toInstant();}
    }
    static void check(String name,boolean result){
        if(!result)throw new AssertionError(name);
        count++; System.out.println("PASS "+name);
    }
    static void reject(String name,Runnable body,String message){
        try{body.run();throw new AssertionError("Accepted: "+name);}
        catch(RuleViolation e){check(name,e.getMessage().contains(message));}
    }
    public static void main(String[] args){
        MutableClock clock=new MutableClock(); TodoService s=AppFactory.inMemory(clock);
        LocalDate today=clock.today, tomorrow=today.plusDays(1);
        reject("01 empty username",()->s.register(" ","abcdefgh"),"Username required");
        reject("01 missing password",()->s.register("a",null),"Username required");
        reject("01 short password",()->s.register("a","1234567"),"Username required");
        s.register(" tina ","password1"); check("01 registered without login",!s.loggedIn());
        reject("01 duplicate trimmed username",()->s.register("tina","password2"),"already exists");
        PasswordHasher h=new PasswordHasher(); String hash=h.hash("password1");
        check("01 hash not plaintext",!hash.contains("password1"));
        check("01 salted hashes",!hash.equals(h.hash("password1")));
        check("01 verify hash",h.matches("password1",hash)&&!h.matches("wrong",hash));
        reject("02 wrong password",()->s.login("tina","bad"),"Invalid username");
        reject("02 missing user",()->s.login("other","password1"),"Invalid username");
        check("02 remains guest",!s.loggedIn());
        s.login(" tina ","password1"); check("02 correct login",s.loggedIn());
        s.logout(); check("03 logout",!s.loggedIn());
        reject("03 guest create",()->s.createList("x"),"Login required");
        reject("03 guest lists",s::viewLists,"Login required");
        reject("03 guest delete list",()->s.deleteList(1),"Login required");
        reject("03 guest add",()->s.addTask(1,"x",Priority.LOW,null),"Login required");
        reject("03 guest view",()->s.viewTasks(1),"Login required");
        reject("03 guest edit",()->s.editTask(1,"x",Priority.LOW,null),"Login required");
        reject("03 guest status",()->s.changeStatus(1,Status.DONE),"Login required");
        reject("03 guest delete",()->s.deleteTask(1,true),"Login required");
        reject("03 guest overdue",s::overdue,"Login required");
        s.login("tina","password1");
        check("05 no lists",s.viewLists().isEmpty());
        reject("04 blank name",()->s.createList(" "),"List name");
        reject("04 oversized name",()->s.createList("a".repeat(41)),"List name");
        long a=s.createList(" Study "),b=s.createList("b".repeat(40)),c=s.createList("C");
        check("04 valid names trimmed, IDs unique",a!=b&&b!=c&&s.viewLists().get(0).name().equals("Study"));
        reject("04 duplicate list",()->s.createList(" Study"),"already exists");
        check("05 empty count zero",s.viewLists().stream().allMatch(l->l.remaining()==0));
        s.deleteList(b);check("06 delete empty",s.viewLists().stream().noneMatch(l->l.id()==b));
        reject("06 missing list",()->s.deleteList(999),"Item not found");
        check("08 empty list",s.viewTasks(a).isEmpty());
        reject("07 invalid list",()->s.addTask(999,"x",Priority.LOW,null),"Item not found");
        reject("07 blank title",()->s.addTask(a," ",Priority.LOW,null),"Title");
        reject("07 oversized title",()->s.addTask(a,"x".repeat(81),Priority.LOW,null),"Title");
        reject("07 invalid priority",()->s.addTask(a,"x",null,null),"priority");
        reject("07 past date",()->s.addTask(a,"x",Priority.LOW,today.minusDays(1)),"Deadline");
        check("07 invalid add unchanged",s.viewTasks(a).isEmpty());
        long t1=s.addTask(a," Exam ",Priority.HIGH,today), t2=s.addTask(a,"Exam",Priority.LOW,tomorrow);
        long t3=s.addTask(c,"x".repeat(80),Priority.MEDIUM,today),t4=s.addTask(c,"Done",Priority.LOW,today);
        long t5=s.addTask(a,"No date",Priority.MEDIUM,null);
        check("07 duplicate title and unique task id",t1!=t2&&s.viewTasks(a).get(0).title().equals("Exam"));
        check("07 initial pending and optional deadline",s.taskDetails(t5).status()==Status.PENDING&&s.taskDetails(t5).due()==null);
        check("08 full task details",s.taskDetails(t1).equals(new Task(t1,a,"Exam",Priority.HIGH,today,Status.PENDING)));
        check("05 remaining counts",s.viewLists().get(0).remaining()==3);
        reject("06 nonempty list",()->s.deleteList(a),"not empty");
        Task original=s.taskDetails(t1);
        reject("09 atomic invalid edit",()->s.editTask(t1,"Changed",Priority.LOW,today.minusDays(1)),"Deadline");
        check("09 unchanged after rejection",s.taskDetails(t1).equals(original));
        s.editTask(t5," Modified ",Priority.HIGH,tomorrow);
        check("09 valid edit",s.taskDetails(t5).title().equals("Modified")&&s.taskDetails(t5).priority()==Priority.HIGH);
        s.editTask(t5,"Modified",Priority.HIGH,null);check("09 remove deadline",s.taskDetails(t5).due()==null);
        s.changeStatus(t4,Status.DONE);
        reject("09 edit complete",()->s.editTask(t4,"x",Priority.LOW,null),"Completed");
        reject("10 same status",()->s.changeStatus(t4,Status.DONE),"unchanged");
        s.changeStatus(t1,Status.DONE);check("10 count after complete",s.viewLists().get(0).remaining()==2);
        s.changeStatus(t1,Status.PENDING);check("10 count after reopen",s.viewLists().get(0).remaining()==3);
        check("11 cancellation",!s.deleteTask(t5,false)&&s.taskDetails(t5).id()==t5);
        check("11 delete pending",s.deleteTask(t5,true));
        long only=s.createList("Only"); long done=s.addTask(only,"Done",Priority.LOW,null);s.changeStatus(done,Status.DONE);
        reject("06 even done task blocks deletion",()->s.deleteList(only),"not empty");
        check("11 delete completed",s.deleteTask(done,true));s.deleteList(only);
        check("12 today is not overdue",s.overdue().isEmpty());
        clock.today=today.plusDays(2);
        var overdue=s.overdue();
        check("12 sort date then ID, exclude done/no date",overdue.stream().map(x->x.task().id()).toList().equals(List.of(t1,t3,t2)));
        check("12 list names",overdue.stream().map(OverdueView::listName).toList().equals(List.of("Study","C","Study")));
        s.logout();s.register("other","password2");s.login("other","password2");
        long other=s.createList("Study");check("04 name uniqueness per owner",other!=a);
        check("05 isolate lists",s.viewLists().size()==1);
        reject("06 foreign list",()->s.deleteList(a),"Item not found");
        reject("07 add to foreign list",()->s.addTask(a,"x",Priority.LOW,null),"Item not found");
        reject("08 foreign tasks",()->s.viewTasks(a),"Item not found");
        reject("09 foreign edit",()->s.editTask(t1,"x",Priority.LOW,null),"Item not found");
        reject("10 foreign status",()->s.changeStatus(t1,Status.DONE),"Item not found");
        reject("11 foreign delete",()->s.deleteTask(t1,true),"Item not found");
        check("12 isolate overdue",s.overdue().isEmpty());
        s.logout();s.login("tina","password1");
        check("Isolation preserved original",s.taskDetails(t1).equals(original));
        System.out.println("TOTAL: "+count+" passed");
    }
}
