#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
OUTPUT="$(mktemp -d)"
trap 'rm -rf "$OUTPUT"' EXIT
javac -d "$OUTPUT" app/src/main/java/com/tetrisringan/app/TetrisEngine.java tests/EngineTest.java
java -cp "$OUTPUT" EngineTest
