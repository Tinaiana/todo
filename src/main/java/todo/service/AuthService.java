package todo.service;
import todo.model.Account;
import todo.repository.AccountRepository;
public class AuthService {
    private final AccountRepository accounts;
    private final PasswordHasher hasher;
    private Long current;
    public AuthService(AccountRepository accounts,PasswordHasher hasher){this.accounts=accounts;this.hasher=hasher;}
    public boolean loggedIn(){return current!=null;}
    public void register(String username,String password){
        String name=username==null?"":username.strip();
        if(name.isEmpty() || password==null || password.codePointCount(0,password.length())<8)
            throw new RuleViolation("Username required; password must have at least 8 characters.");
        if(accounts.findByUsername(name).isPresent())throw new RuleViolation("Username already exists.");
        accounts.insert(name,hasher.hash(password));
    }
    public void login(String username,String password){
        if(loggedIn())throw new RuleViolation("Log out first.");
        String name=username==null?"":username.strip();
        Account a=accounts.findByUsername(name).orElse(null);
        if(a==null||!hasher.matches(password,a.passwordHash()))throw new RuleViolation("Invalid username or password.");
        current=a.id();
    }
    public void logout(){requireUser();current=null;}
    public long requireUser(){if(current==null)throw new RuleViolation("Login required.");return current;}
}
