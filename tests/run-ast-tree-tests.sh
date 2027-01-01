#!/bin/bash
set -euo pipefail

cd "$(dirname "$0")/.."

explicit_output=$(bash scripts/ast-tree.sh tests/valid/identifiers-script.js)
if ! grep -Fq "Program" <<< "$explicit_output" \
    || ! grep -Fq "Identifier [name=let]" <<< "$explicit_output"; then
    printf 'Expected AST output for the explicit source file:\n%s\n' "$explicit_output" >&2
    exit 1
fi

default_output=$(bash scripts/ast-tree.sh)
if ! grep -Fq "Program" <<< "$default_output"; then
    printf 'Expected AST output for the default source file:\n%s\n' "$default_output" >&2
    exit 1
fi

temp_file=$(mktemp "${TMPDIR:-/tmp}/ast tree.XXXXXX.js")
trap 'rm -f -- "$temp_file"' EXIT
printf 'const astTreePathWithSpaces = 1;\nlet astTreeLetBinding = 2;\nconst [astTreeDestructured] = [];\nconst { astTreeObjectBinding: astTreeObjectAlias } = {};\nfor (const astTreeForBinding of []) {}\n' \
    > "$temp_file"
space_path_output=$(bash scripts/ast-tree.sh "$temp_file")
if ! grep -Fq "Identifier [name=astTreePathWithSpaces]" <<< "$space_path_output" \
    || ! grep -Fq "Identifier [name=astTreeLetBinding]" <<< "$space_path_output" \
    || ! grep -Fq "Identifier [name=astTreeDestructured]" <<< "$space_path_output" \
    || ! grep -Fq "Identifier [name=astTreeObjectAlias]" <<< "$space_path_output" \
    || ! grep -Fq "Identifier [name=astTreeForBinding]" <<< "$space_path_output"; then
    printf 'Expected AST output for a quoted path containing spaces:\n%s\n' \
        "$space_path_output" >&2
    exit 1
fi

echo "AST tree checks passed"
