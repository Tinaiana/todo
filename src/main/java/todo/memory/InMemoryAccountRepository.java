package todo.memory;
import todo.model.Account;
import todo.repository.*;
import java.util.*;
public class InMemoryAccountRepository implements AccountRepository {
    private final Map<String,Account> data=new LinkedHashMap<>();
    private long next=1;
    public Optional<Account> findByUsername(String username){return Optional.ofNullable(data.get(username));}
    public Account insert(String username,String passwordHash){
        if(data.containsKey(username))throw new DataAccessException("Duplicate account",null);
        Account a=new Account(next++,username,passwordHash);data.put(username,a);return a;
    }
}
