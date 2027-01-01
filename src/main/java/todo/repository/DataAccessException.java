package todo.repository;
public class DataAccessException extends todo.error.ApplicationFailure {
    public DataAccessException(String message, Throwable cause) { super(message,cause); }
}
