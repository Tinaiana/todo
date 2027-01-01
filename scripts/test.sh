#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/build.sh
java -cp build/classes todo.BehaviorTest
java -cp build/classes todo.RepositoryTest
