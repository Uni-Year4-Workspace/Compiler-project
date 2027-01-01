#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=common.sh
source "$SCRIPT_DIR/common.sh"

require_tool java
require_tool javac
require_jar

# Clean only generated artifacts, guarded to stay inside the project root.
case "$GEN_DIR" in
    "$PROJECT_ROOT"/gen) ;;
    *) echo "Error: refusing to clean unexpected gen path: $GEN_DIR" >&2; exit 1 ;;
esac
case "$CLASSES_DIR" in
    "$PROJECT_ROOT"/output/classes) ;;
    *) echo "Error: refusing to clean unexpected classes path: $CLASSES_DIR" >&2; exit 1 ;;
esac
rm -rf -- "$GEN_DIR"
mkdir -p "$GEN_DIR" "$CLASSES_DIR"
find "$CLASSES_DIR" -mindepth 1 ! -name ".gitkeep" -exec rm -rf -- {} +

# ANTLR writes output mirroring the input path, so run it from grammar/
# with bare grammar file names to land sources directly in gen/.
# -package gen gives generated sources their package; no post-processing.
(
    cd "$PROJECT_ROOT/grammar"
    java -jar "$ANTLR_JAR" -Dlanguage=Java -visitor -no-listener -package gen -o "$GEN_DIR" JavaScriptLexer.g4
    java -jar "$ANTLR_JAR" -Dlanguage=Java -visitor -no-listener -package gen -o "$GEN_DIR" -lib "$GEN_DIR" JavaScriptParser.g4
)

javac --release 17 -cp "$ANTLR_JAR" -d "$CLASSES_DIR" "$GEN_DIR"/*.java "$PROJECT_ROOT"/ast/*.java "$PROJECT_ROOT"/driver/*.java

echo "Build succeeded. Classes written to output/classes"
