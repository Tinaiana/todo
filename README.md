# To Do List — Individual practical midterm
**Tina Shakerian (تینا شاکریان)** • **40213420**

Java 17+ console application implementing all twelve user stories from the Software Design Principles midterm. Storage is intentionally in memory; exiting the process loses data.

## Quick start
Requirements: JDK 17+ (no third-party dependencies). On Linux/macOS/Git Bash:
```bash
bash scripts/run.sh
bash scripts/test.sh
```
On Windows PowerShell:
```powershell
New-Item -ItemType Directory -Force build/classes | Out-Null
$files = Get-ChildItem -Recurse src/main/java,src/test/java -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d build/classes $files
java -cp build/classes todo.Main
java -cp build/classes todo.BehaviorTest
java -cp build/classes todo.RepositoryTest
```

Menu: 1 register, 2 login, 3 logout, 4 create list, 5 lists, 6 delete empty list, 7 add task, 8 view tasks, 9 edit, 10 status, 11 delete with confirmation, 12 overdue, 0 exit. Priorities LOW/MEDIUM/HIGH; dates YYYY-MM-DD; status PENDING/DONE. Editing: blank retains old input, "-" removes deadline. Names are trimmed and case-sensitive. Interactive passwords are masked where a real console is available; piped input uses Scanner.

## Project structure
- `src/main/java/todo/model` — immutable domain records, enums, read views.
- `service` — use cases, ownership, validation, password hashing.
- `repository` — ports with documented contracts.
- `memory` — single-threaded RAM adapters.
- `cli` — terminal UI only.
- `Main.java`, `AppFactory.java` — composition root.
- `src/test/java/todo` — dependency-free executable tests.
- `docs/domain.md` — numbered domain stories and alternatives.
- `docs/architecture.md` — responsibilities, SOLID, contracts and behavior.
- `docs/diagrams` — editable Graphviz DOT sources and SVG/PNG renders.
- `docs/evidence` — actual baseline/final test and CLI transcripts.
- `docs/report.pdf` — Persian report.

## History
Branches: main, develop, stage-1-domain, stage-2-initial, stage-3-layered, stage-4-uml, stage-5-delivery. The baseline is preserved on `stage-2-initial` (and in the local archive tag `initial-v1`).
Published in the private personal repository [Tinaiana/todo](https://github.com/Tinaiana/todo). Each stage has a real Pull Request into develop; the release integrates develop into main. See [GitHub PR evidence](docs/evidence/github-prs.md).
