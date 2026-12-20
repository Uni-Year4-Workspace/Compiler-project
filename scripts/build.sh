#!/bin/bash
set -e

cd "$(dirname "$0")/.."
JAR="$HOME/.m2/repository/org/antlr/antlr4-runtime/4.13.2/antlr4-runtime-4.13.2.jar"
ANTLR="lib/antlr-4.13.2-complete.jar"

mkdir -p gen output/classes

# 1) Generate the lexer and its token vocabulary.
java -jar "$ANTLR" -Dlanguage=Java -Xexact-output-dir -o gen grammar/JavaScriptLexer.g4

# 2) Generate the parser using the lexer token vocabulary.
java -jar "$ANTLR" -Dlanguage=Java -Xexact-output-dir -lib gen -o gen grammar/JavaScriptParser.g4

# 3) Compile the generated sources and driver.
javac --release 17 -cp "$JAR" -d output/classes gen/*.java driver/Main.java driver/ParserMain.java

echo "Build OK"