#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/classes
find src/main/java src/test/java -name '*.java' > build/sources.txt
if command -v javac >/dev/null; then javac -source 17 -target 17 -encoding UTF-8 -d build/classes @build/sources.txt
else java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -encoding UTF-8 -d build/classes @build/sources.txt; fi
