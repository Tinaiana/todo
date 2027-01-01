# Domain stories
Actor G = Guest; U = authenticated user. Work objects: Account, Session, TaskList, Task, Title, Priority, DueDate, Status. A rejected operation leaves data unchanged.
| Story | Numbered main activities | Separate alternatives |
|---|---|---|
| 1 Register | 1 G enters name/password; 2 system validates; 3 system hashes password; 4 system stores Account | 2a missing/short password; 2b duplicate trimmed name → reject |
| 2 Login | 1 G enters credentials; 2 system finds Account; 3 verifies hash; 4 starts Session | 2a unknown or 3a mismatch → remain Guest |
| 3 Logout | 1 U requests logout; 2 system clears Session | 2a no session → reject |
| 4 Create list | 1 U enters name; 2 system validates length/uniqueness; 3 saves TaskList | 2a invalid/duplicate → reject |
| 5 View lists | 1 U requests lists; 2 system reads owned lists/tasks; 3 displays ID/name/open count | 2a no lists → empty message |
| 6 Delete list | 1 U selects list; 2 system checks ownership; 3 checks emptiness; 4 removes list | 2a missing/foreign → not found; 3a any task → reject |
| 7 Add task | 1 U selects list and enters title/priority/date; 2 system checks ownership; 3 validates values; 4 saves pending Task | 2a not found; 3a invalid title/priority/date → reject |
| 8 View tasks | 1 U selects list; 2 system checks ownership; 3 displays ID/title/priority/deadline/status | 2a not found; 3a empty → message; 3b no deadline → no deadline |
| 9 Edit task | 1 U selects task and submits replacement values; 2 system checks ownership/status; 3 validates all values; 4 replaces task atomically | 2a not found; 2b done → reject; 3a any invalid → no change |
| 10 Change status | 1 U selects task and new status; 2 system checks ownership; 3 verifies different status; 4 replaces task | 2a not found; 3a same status → reject |
| 11 Delete task | 1 U selects task; 2 system checks ownership; 3 U confirms; 4 system removes task | 2a not found; 3a cancel → unchanged |
| 12 Overdue | 1 U requests overdue; 2 system reads owned tasks; 3 filters pending with date < today; 4 sorts by date then ID; 5 presents task + list name | 3a no overdue → empty message |
Common alternative for stories 4–12: before activity 1, absent session → login required; missing and foreign IDs have identical message.
