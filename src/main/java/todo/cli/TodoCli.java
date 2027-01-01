package todo.cli;
import todo.model.*;
import todo.service.*;
import todo.error.ApplicationFailure;
import java.time.*;
import java.util.*;
import java.io.*;
public class TodoCli {
    private final TodoService service;
    private final Scanner in;
    private final PrintStream out;
    private final Console console = System.console();
    public TodoCli(TodoService service, Scanner in, PrintStream out) {
        this.service=service; this.in=in; this.out=out;
    }
    public void run() {
        out.println("To Do List | Tina Shakerian");
        while (true) {
            out.println(service.loggedIn() ?
                "3 Logout | 4 Create list | 5 Lists | 6 Delete list | 7 Add task | 8 Tasks | 9 Edit | 10 Status | 11 Delete task | 12 Overdue | 0 Exit":
                "1 Register | 2 Login | 0 Exit");
            String choice;
            try { choice=line().strip(); } catch (NoSuchElementException e) { return; }
            try {
                if(choice.equals("0"))return;
                if(!service.loggedIn() && choice.matches("([3-9]|1[012])")) throw new RuleViolation("Login required.");
                switch(choice) {
                    case "1" -> { if(service.loggedIn()) throw new RuleViolation("Log out first."); service.register(read("Username"),password()); out.println("Registered."); }
                    case "2" -> { if(service.loggedIn()) throw new RuleViolation("Log out first."); service.login(read("Username"),password()); out.println("Logged in."); }
                    case "3" -> { service.logout(); out.println("Logged out."); }
                    case "4" -> out.println("Created list ID: "+service.createList(read("List name")));
                    case "5" -> { var ls=service.viewLists(); if(ls.isEmpty())out.println("No lists."); for(var l:ls)out.println(l.id()+" | "+l.name()+" | Remaining: "+l.remaining()); }
                    case "6" -> { service.deleteList(id("List ID")); out.println("List deleted."); }
                    case "7" -> { long list=id("List ID"); service.viewTasks(list); out.println("Created task ID: "+service.addTask(list,read("Title"),priority(),date(read("Deadline YYYY-MM-DD (blank = none)")))); }
                    case "8" -> { var ts=service.viewTasks(id("List ID")); if(ts.isEmpty())out.println("No tasks."); for(var t:ts)show(t); }
                    case "9" -> { long id=id("Task ID"); Task t=service.taskDetails(id); if(t.status()==Status.DONE)throw new RuleViolation("Completed tasks cannot be edited.");
                        String title=read("Title (blank = keep)"); String p=read("Priority LOW/MEDIUM/HIGH (blank = keep)"); String d=read("Deadline YYYY-MM-DD (blank = keep, '-' = remove)");
                        service.editTask(id,title.isEmpty()?t.title():title,p.isEmpty()?t.priority():parsePriority(p),d.isEmpty()?t.due():d.equals("-")?null:date(d)); out.println("Task updated."); }
                    case "10" -> { long id=id("Task ID"); service.taskDetails(id); service.changeStatus(id,parseStatus(read("Status PENDING/DONE"))); out.println("Status changed."); }
                    case "11" -> { long id=id("Task ID"); service.taskDetails(id); boolean confirmed=read("Delete task? y/N").strip().equalsIgnoreCase("y"); out.println(service.deleteTask(id,confirmed)?"Task deleted.":"Cancelled."); }
                    case "12" -> { var ts=service.overdue(); if(ts.isEmpty())out.println("No overdue tasks."); for(var t:ts){out.println("List: "+t.listName());show(t.task());} }
                    default -> out.println("Invalid option.");
                }
            } catch (RuleViolation e) { out.println("Error: "+e.getMessage()); }
              catch (ApplicationFailure e) { out.println("Error: Data access failed."); }
              catch (DateTimeException | IllegalArgumentException e) { out.println("Error: Invalid input."); }
              catch (NoSuchElementException e) { return; }
        }
    }
    private String read(String prompt) { out.print(prompt+": "); return line(); }
    private String line() { if(console==null)return in.nextLine(); String s=console.readLine(); if(s==null)throw new NoSuchElementException(); return s; }
    private String password() {
        Console c=console;
        if(c!=null && in!=null) { char[] p=c.readPassword("Password: "); if(p==null)throw new NoSuchElementException(); String result=new String(p); Arrays.fill(p,'\0'); return result; }
        return read("Password");
    }
    private long id(String prompt) { return Long.parseLong(read(prompt).strip()); }
    private Priority priority(){ return parsePriority(read("Priority LOW/MEDIUM/HIGH")); }
    private Priority parsePriority(String s){ return Priority.valueOf(s.strip().toUpperCase(Locale.ROOT)); }
    private Status parseStatus(String s){ return Status.valueOf(s.strip().toUpperCase(Locale.ROOT)); }
    private LocalDate date(String s){ return s.isBlank()?null:LocalDate.parse(s.strip()); }
    private void show(Task t){out.println(t.id()+" | "+t.title()+" | "+t.priority()+" | "+(t.due()==null?"No deadline":t.due())+" | "+t.status());}
}
