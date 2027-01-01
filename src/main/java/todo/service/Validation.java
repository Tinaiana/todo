package todo.service;
import todo.model.Priority;
import java.time.LocalDate;
public final class Validation {
    private Validation(){}
    public static String checked(String value,int max,String label){
        String s=value==null?"":value.strip();
        if(s.isEmpty()||s.codePointCount(0,s.length())>max)throw new RuleViolation(label+" must be 1-"+max+" characters.");
        return s;
    }
    public static void details(Priority priority,LocalDate due,LocalDate today){
        if(priority==null)throw new RuleViolation("Invalid priority.");
        if(due!=null && due.isBefore(today))throw new RuleViolation("Deadline must be today or later.");
    }
}
