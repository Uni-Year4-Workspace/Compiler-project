#!/usr/bin/env bash
# Shared setup for the Compiler-project scripts. Sourced, not executed.
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "$SCRIPT_DIR/.." && pwd)"
ANTLR_JAR="$PROJECT_ROOT/lib/antlr-4.13.2-complete.jar"
GEN_DIR="$PROJECT_ROOT/gen"
CLASSES_DIR="$PROJECT_ROOT/output/classes"
CLASSPATH="$CLASSES_DIR:$ANTLR_JAR"

require_tool() {
    if ! command -v "$1" >/dev/null 2>&1; then
        echo "Error: required tool not found in PATH: $1" >&2
        exit 1
    fi
}

require_jar() {
    if [ ! -f "$ANTLR_JAR" ]; then
        echo "Error: ANTLR jar not found: $ANTLR_JAR" >&2
        exit 1
    fi
}

require_built() {
    if [ ! -f "$CLASSES_DIR/$1.class" ]; then
        echo "Error: $1.class not found. Run scripts/build.sh first." >&2
        exit 1
    fi
}
