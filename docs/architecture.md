# Layered design and repository contracts
CLI -> TodoService facade -> AuthService / ListService / TaskService -> repository interfaces.
AppFactory alone creates concrete implementations; Ownership centralizes session/object checks.
Repositories operate on immutable records; search returning Optional.empty or an empty List means absence, never storage failure. A DataAccessException is separately caught as ApplicationFailure by CLI. Inserts allocate IDs; updates/delete require an existing ID and do not partially mutate. Single-threaded CLI, in-memory maps; no cross-process persistence or concurrent transactions.
| Story | CLI | Service | Repository |
|---|---|---|---|
| 1 | Collect credentials, print result | Auth validates trimmed name and length, hashes | Account findByUsername/insert |
| 2 | Collect credentials | Auth verifies hash and sets current ID | Account findByUsername |
| 3 | Logout option | Auth clears session | none |
| 4 | Read list name | List validates and checks per-owner name | List findByOwner/insert |
| 5 | Display ID/name/count or empty | List computes pending count | List findByOwner; Task findByList |
| 6 | Read ID; print reason | List checks owner and complete emptiness | List findById/delete; Task findByList |
| 7 | Read ID, title, priority and date | Task validates ownership and details | List findById; Task insert |
| 8 | Read list ID and display tasks | Task validates ownership | List findById; Task findByList |
| 9 | Read ID and replacements | Task checks pending and validates all changed values before immutable replacement | Task findById/update; List findById |
| 10 | Read ID and new status | Task rejects unchanged state; count is derived | Task findById/update; List findById |
| 11 | Confirm y/N | Task checks ownership then deletes iff confirmed | Task findById/delete; List findById |
| 12 | Present overdue + list name | Task scopes to owner, filters and sorts | List findByOwner; Task findByList |
## SOLID
- SRP: CLI presentation, Auth authentication, List list workflows, Task task workflows, Ownership access check, Validation validation, PasswordHasher cryptography, adapters storage.
- OCP: alternate persistence adapter implements the appropriate repository interface; no change to services.
- LSP: all adapters must return empty for missing search and throw DataAccessException on failure; no weakening of contract.
- ISP: three small interfaces by aggregate, no generic unrelated CRUD.
- DIP: service constructors depend on repository abstractions; composition root supplies instances.
## Behavior
The 67 baseline assertions were run in both initial and redesigned builds. Output matches exactly (see evidence). The final build adds eight repository/edge checks, including a refinement permitting editing an overdue task without changing its historical deadline, and early CLI authorization for adding a task. CLI smoke transcript matches before/after refactoring.
