#!/usr/bin/env bash
# Deliverable tests: valid programs must match saved golden output;
# error programs must exit non-zero with empty stdout (no tree).
set -u
cd "$(dirname "$0")/.." || exit 1
fail=0
for f in tests/deliverables/valid-*.js; do
  b=$(basename "$f" .js)
  out=$(mktemp)
  if bash scripts/ast-tree.sh "$f" > "$out" 2>/dev/null && diff -q "$out" "tests/deliverables/outputs/$b.txt" >/dev/null; then
    echo "PASS $b"
  else
    echo "FAIL $b"; fail=1
  fi
  rm -f "$out"
done
for f in tests/deliverables/error-*.js; do
  b=$(basename "$f" .js)
  out=$(mktemp)
  bash scripts/ast-tree.sh "$f" > "$out" 2>/dev/null
  code=$?
  if [ "$code" -ne 0 ] && [ ! -s "$out" ]; then
    echo "PASS $b (exit $code, no tree)"
  else
    echo "FAIL $b (exit $code)"; fail=1
  fi
  rm -f "$out"
done
if [ "$fail" -eq 0 ]; then echo "All deliverable tests passed."; else echo "Deliverable tests FAILED."; fi
exit "$fail"
