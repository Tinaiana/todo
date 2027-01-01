#!/usr/bin/env bash
# Run ONLY for a newly created empty private repository. Requires gh auth.
set -euo pipefail
cd "$(dirname "$0")/.."
repo="${1:-Tinaiana/todo}"
gh auth status
gh repo view "$repo" --json nameWithOwner,visibility
[[ "$(gh repo view "$repo" --json visibility --jq .visibility)" == "PRIVATE" ]] || { echo "Expected a private repository." >&2; exit 1; }
remote="https://github.com/$repo.git"
if [[ -n "$(git ls-remote "$remote")" ]]; then
  echo "Remote must be empty. Stopping without changing its refs." >&2; exit 1
fi
git remote add submission "$remote"
root=$(git rev-list --max-parents=0 main)
git push submission "$root:refs/heads/main" "$root:refs/heads/develop"
for stage in stage-1-domain stage-2-initial stage-3-layered stage-4-uml stage-5-delivery; do
  git push submission "$stage:refs/heads/$stage"
  pr=$(gh pr create --repo "$repo" --base develop --head "$stage" --title "Merge $stage" --body "Individual midterm stage: $stage")
  gh pr merge --repo "$repo" "$pr" --merge
done
pr=$(gh pr create --repo "$repo" --base main --head develop --title "Release final To Do List" --body "Merge the completed and tested implementation")
gh pr merge --repo "$repo" "$pr" --merge
git push submission initial-v1
git fetch submission
git diff --exit-code main submission/main -- src docs scripts README.md
