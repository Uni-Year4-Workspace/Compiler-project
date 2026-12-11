#!/bin/bash
# Runs ParserMain on every test file and diffs against tests/expected/<name>.out
# Usage: scripts/test-parser.sh            -> check all tests
#        scripts/test-parser.sh --update   -> (re)generate expected outputs
cd "$(dirname "$0")/.."
JAR=~/.m2/repository/org/antlr/antlr4-runtime/4.13.2/antlr4-runtime-4.13.2.jar
mkdir -p tests/expected
pass=0; fail=0
for f in tests/valid/*.js tests/errors/*.js; do
    name=$(basename "$f" .js)
    out="tests/expected/$name.out"
    actual=$(java -cp $JAR:output/classes ParserMain "$f")
    if [ "$1" = "--update" ]; then
        printf '%s\n' "$actual" > "$out"
        echo "updated $out"
        continue
    fi
    if [ ! -f "$out" ]; then
        echo "MISSING expected: $out (run with --update)"; fail=$((fail+1)); continue
    fi
    if diff -q <(printf '%s\n' "$actual") "$out" > /dev/null; then
        echo "PASS $f"; pass=$((pass+1))
    else
        echo "FAIL $f"; diff <(printf '%s\n' "$actual") "$out" | head -20; fail=$((fail+1))
    fi
done
[ "$1" = "--update" ] && exit 0
echo "---- $pass passed, $fail failed ----"
[ $fail -eq 0 ]