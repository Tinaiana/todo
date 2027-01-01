package todo.repository;
public class DataAccessException extends todo.service.ApplicationFailure {
    public DataAccessException(String message, Throwable cause) { super(message,cause); }
}
