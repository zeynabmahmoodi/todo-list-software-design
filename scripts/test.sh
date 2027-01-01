#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf out-test && mkdir -p out-test
find src/main/java src/test/java -name '*.java' -print0 | xargs -0 javac -encoding UTF-8 -d out-test
java -Dfile.encoding=UTF-8 -cp out-test todo.AcceptanceTest
