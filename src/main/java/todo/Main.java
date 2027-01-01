package todo;
import todo.cli.TodoCli;
import todo.service.TodoService;
import java.time.Clock;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        new TodoCli(new TodoService(Clock.systemDefaultZone()),new Scanner(System.in),System.out).run();
    }
}
