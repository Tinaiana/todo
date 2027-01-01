package todo.service;
public class ApplicationFailure extends RuntimeException {
    public ApplicationFailure(String message,Throwable cause){super(message,cause);}
}
