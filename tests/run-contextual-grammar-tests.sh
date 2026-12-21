#!/bin/bash
set -euo pipefail

cd "$(dirname "$0")/.."

expect_errors_on_lines() {
    local source="$1"
    shift
    local output
    output=$(bash scripts/runtree.sh "$source")
    if ! grep -Fq -- '--- Parse failed ---' <<< "$output" \
        || ! grep -Eq '^--- Syntax Errors: [1-9][0-9]* ---$' <<< "$output"; then
        printf 'Expected parse failure for %s:\n%s\n' "$source" "$output" >&2
        return 1
    fi
    local line
    for line in "$@"; do
        if ! grep -Fq -- "Error at $line:" <<< "$output"; then
            printf 'Expected a syntax error on line %s of %s:\n%s\n' \
                "$line" "$source" "$output" >&2
            return 1
        fi
    done
}

expect_parse_success() {
    local source="$1"
    local output
    output=$(bash scripts/runtree.sh "$source")
    if ! grep -Fq -- '--- Parse successful ---' <<< "$output"; then
        printf 'Expected parse success for %s:\n%s\n' "$source" "$output" >&2
        return 1
    fi
}

expect_errors_on_lines tests/errors/let-assignment.js 1
expect_errors_on_lines tests/errors/let-declaration.js 1
expect_errors_on_lines tests/errors/let-updates.js 1 2 3
expect_errors_on_lines tests/errors/strict-reserved-bindings.js 2 3 4 5 6
expect_errors_on_lines tests/errors/contextual-generator-yield.js 2 3
expect_errors_on_lines tests/errors/contextual-module-await.mjs 1 2 3 4
module_output=$(bash scripts/runtree.sh tests/errors/contextual-module-await.mjs)
if ! grep -Fq -- '--- Syntax Errors: 4 ---' <<< "$module_output"; then
    printf 'Expected one diagnostic per invalid module construct:\n%s\n' "$module_output" >&2
    exit 1
fi
expect_errors_on_lines tests/errors/contextual-async-await.js 2 3 4
expect_errors_on_lines tests/errors/hard-keywords.js 1 2 3 4 5 6
expect_errors_on_lines tests/errors/line-terminator-throw.js 3
expect_parse_success tests/valid/identifiers-script.js
expect_parse_success tests/valid/contextual-grammar.js
expect_parse_success tests/valid/contextual-grammar.mjs
line_terminator_output=$(bash scripts/runtree.sh tests/valid/line-terminators.js)
if ! grep -Fq -- '--- Parse successful ---' <<< "$line_terminator_output" \
    || ! grep -Fq -- '└── async' <<< "$line_terminator_output" \
    || grep -Fq -- '├── async' <<< "$line_terminator_output"; then
    printf 'Expected async and function on separate lines to parse as separate statements:\n%s\n' "$line_terminator_output" >&2
    exit 1
fi
return_tree=$(sed -n '/returnStatement/,/expressionStatement/p' <<< "$line_terminator_output")
if grep -Fq -- 'expressionSequence' <<< "$return_tree"; then
    printf 'Expected return to have no argument across a line terminator:\n%s\n' "$return_tree" >&2
    exit 1
fi
break_tree=$(sed -n '/breakStatement/,/expressionStatement/p' <<< "$line_terminator_output")
continue_tree=$(sed -n '/continueStatement/,/expressionStatement/p' <<< "$line_terminator_output")
if grep -Fq -- 'label' <<< "$break_tree" || grep -Fq -- 'label' <<< "$continue_tree"; then
    printf 'Expected break/continue labels after line terminators to be separate statements:\n%s\n%s\n' \
        "$break_tree" "$continue_tree" >&2
    exit 1
fi
if ! grep -Fq -- '├── ++' <<< "$line_terminator_output"; then
    printf 'Expected ++ on the following line to parse as a prefix update:\n%s\n' "$line_terminator_output" >&2
    exit 1
fi

echo "Contextual grammar checks passed"
