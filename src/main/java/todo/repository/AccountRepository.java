package todo.repository;
import todo.model.Account;
import java.util.Optional;
public interface AccountRepository {
    /** Empty means no matching username; failure throws DataAccessException. */
    Optional<Account> findByUsername(String username);
    /** Insert a unique account, return stored entity with new ID; failure throws DataAccessException. */
    Account insert(String username, String passwordHash);
}
