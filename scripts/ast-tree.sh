#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=common.sh
source "$SCRIPT_DIR/common.sh"

require_tool java
require_jar
require_built AstTree

# A relative input path resolves against the caller working directory;
# only the default input is anchored to the project root.
INPUT="${1:-$PROJECT_ROOT/tests/valid/template.js}"
exec java -cp "$CLASSPATH" AstTree "$INPUT"
