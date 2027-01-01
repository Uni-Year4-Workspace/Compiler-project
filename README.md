# Compiler Project

Java 17 JavaScript lexer and parser built with ANTLR 4.13.2, with an AST builder and tree printer.

Build the project before running the tools:

```bash
bash scripts/build.sh
```

Print the AST for a JavaScript file:

```bash
bash scripts/ast-tree.sh path/to/file.js
```

The file path is optional. If omitted, the script analyzes `tests/valid/input.js`.
The AST output includes declarations, expressions, and binding patterns.

Other commands:

- `bash scripts/run.sh [path/to/file.js]` prints lexer tokens and parse status.
- `bash scripts/runtree.sh [path/to/file.js]` prints the ANTLR parse tree.
- `bash tests/run-ast-tree-tests.sh` checks AST file selection and tree output.
- `bash tests/run-contextual-grammar-tests.sh` checks parser grammar behavior.
