#!/bin/bash
cd "$(dirname "$0")/.."
JAR=~/.m2/repository/org/antlr/antlr4-runtime/4.13.2/antlr4-runtime-4.13.2.jar

mkdir -p gen output/classes

# 1) توليد بنفس إصدار المكتبة (4.13.2)
java -jar lib/antlr-4.13.2-complete.jar -Dlanguage=Java -Xexact-output-dir -o gen grammar/JavaScriptLexer.g4 &&

# 2) توليد البارسر (-lib gen حتى يجد JavaScriptLexer.tokens الخاص بـ tokenVocab)
java -jar lib/antlr-4.13.2-complete.jar -Dlanguage=Java -Xexact-output-dir -o gen -lib gen grammar/JavaScriptParser.g4 &&

# 3) كمبايل (gen/*.java تشمل البارسر الآن)
javac --release 17 -cp $JAR -d output/classes gen/*.java driver/Main.java driver/ParserMain.java &&

echo "Build OK"