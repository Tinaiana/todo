# GitHub and Courses delivery
Local Git branches and commits are included in the ZIP (.git) and optional bundle. Remote publishing requires an authorized GitHub session.
1. Sign in to GitHub as Tinaiana; create a new **private**, empty repository named todo-40213420 (do not initialize README).
2. Extract the project; enter todo-40213420. Install GitHub CLI and run `gh auth login`.
3. Run `bash scripts/publish-github.sh`. It pushes the baseline root to main and develop, then pushes each stage and opens/merges a real PR into develop; lastly opens and merges develop -> main. Run only against a fresh empty repository. It stops on failures and must not be blindly rerun.
4. Update docs/report.pdf with verified repository URL and PR evidence if required; upload to repository.
5. Submit the report and repository URL in Courses; verify that the instructor can access the repository.
