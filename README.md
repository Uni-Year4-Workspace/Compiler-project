# Compiler-project

Initial JavaScript lexer project structure. Source and script files are empty placeholders; implementation will be added later.

- `grammar/JavaScriptLexer.g4`: lexer grammar.
- `driver/`: Node.js entry point, token printer, and lexical error classes/listener.
- `generated/`: generated ANTLR files; do not edit manually.
- `lib/`: ANTLR tool jar used to generate the lexer.
- `scripts/`: build and run scripts.
- `tests/valid/`, `tests/errors/`, and `tests/expected/`: lexer test fixtures.
- `output/`: runtime results.
- `package.json`: Node.js project metadata and ANTLR runtime dependency.

# Compiler Project — Phase 2: JavaScript Parser

Phase 2 adds a **parser** on top of the phase-1 lexer. It reads the token stream produced by
`JavaScriptLexer`, builds a **parse tree** for valid JavaScript programs, and reports clear,
positioned **syntax errors** for invalid ones — matching JavaScript's operator precedence and
associativity.

- **Tool:** ANTLR 4.13.2 (Java target)
- **Language:** Java 17
- **Phase 1 is untouched:** `JavaScriptLexer.g4`, `Main.java`, and `run.sh` are byte-identical to phase 1.

```
source.js
   │  CharStream (UTF-8)
   ▼
JavaScriptLexer ──► tokens ──► CommonTokenStream (default channel only)
   │                                   │
   │ ERRORS channel (lexical errors)   ▼
   │                          JavaScriptParser.program()
   │                                   │
   │                    ┌──────────────┴──────────────┐
   │                 no errors                     errors
   │                    │                             │
   │              LISP parse tree              listener messages
   │                    │                             │
   └────────────────────┴──────────┬──────────────────┘
                                   ▼
                 merged + sorted: "Error at line:col message"
```

---

## Table of Contents

1. [Project Structure](#1-project-structure)
2. [Requirements](#2-requirements)
3. [Build & Run](#3-build--run)
4. [Output Format](#4-output-format)
5. [Grammar Design](#5-grammar-design)
6. [Supported Language Constructs](#6-supported-language-constructs)
7. [Error Reporting](#7-error-reporting)
8. [Testing](#8-testing)
9. [Design Decisions & Deviations from Real JS](#9-design-decisions--deviations-from-real-js)
10. [Known Limitations](#10-known-limitations)
11. [Lexer vs Parser — Conceptual Notes](#11-lexer-vs-parser--conceptual-notes)
12. [Troubleshooting](#12-troubleshooting)
13. [References](#13-references)

---

## 1. Project Structure

```
Compiler-project/
├── driver/
│   ├── Main.java                 # Phase 1 driver — tokens (unchanged)
│   └── ParserMain.java           # Phase 2 driver — parse tree / errors (new)
├── grammar/
│   ├── JavaScriptLexer.g4        # Phase 1 lexer grammar (unchanged)
│   └── JavaScriptParser.g4       # Phase 2 parser grammar (new)
├── lib/
│   └── antlr-4.13.2-complete.jar # ANTLR tool + runtime
├── gen/                          # ANTLR-generated Java sources (build output)
├── output/classes/               # Compiled classes (build output)
├── scripts/
│   ├── build.sh                  # Generates lexer + parser, compiles both drivers
│   ├── run.sh                    # Phase 1 runner (unchanged)
│   ├── run-parser.sh           # Phase 2 runner (new)
│   └── test-parser.sh            # Phase 2 regression runner (new)
├── tests/
│   ├── valid/
│   │   ├── input.js              # Phase 1 suite — must also parse (promoted)
│   │   ├── template.js           # Template escapes (promoted)
│   │   ├── precedence.js         # 15 precedence / associativity probes (new)
│   │   ├── functions.js          # Every function variation (new)
│   │   └── statements.js         # Statements, control flow, ASI, classes (new)
│   ├── errors/
│   │   ├── errors.js             # Lexical errors (promoted)
│   │   ├── errors_template.js    # Unterminated template (promoted)
│   │   └── parser_errors.js      # Syntax errors (new)
│   └── expected/                 # *.out snapshots for regression diffs
├── package.json / package-lock.json
└── README.md
```

---

## 2. Requirements

| Requirement | Version / Notes |
|---|---|
| JDK | 17 (`javac --release 17`) |
| ANTLR | 4.13.2 — tool jar in `lib/`, runtime jar referenced by the scripts |
| Shell | bash (Linux/macOS; on Windows use Git Bash or WSL) |

The scripts expect the runtime jar at
`~/.m2/repository/org/antlr/antlr4-runtime/4.13.2/antlr4-runtime-4.13.2.jar`.
If you don't have it, see [Troubleshooting](#12-troubleshooting) — the complete jar in `lib/`
also works as a runtime classpath.

---

## 3. Build & Run

### Build everything

```bash
scripts/build.sh
```

Three steps:

1. Generate the lexer: `antlr … -o gen grammar/JavaScriptLexer.g4`
2. Generate the parser: `antlr … -o gen -lib gen grammar/JavaScriptParser.g4`
   — `-lib gen` is required so `tokenVocab = JavaScriptLexer` finds
   `JavaScriptLexer.tokens`, which step 1 wrote into `gen/`.
3. Compile: `javac … gen/*.java driver/Main.java driver/ParserMain.java`

### Run

```bash
scripts/run.sh        [file.js]   # Phase 1: token list (unchanged behavior)
scripts/run-parser.sh [file.js]   # Phase 2: parse tree or errors
                                  # default file: tests/valid/input.js
```

### Regression tests

```bash
scripts/test-parser.sh --update   # one-time: snapshot expected outputs
scripts/test-parser.sh            # diff every test against tests/expected/*.out
```

### Manual equivalent (if you prefer no scripts)

```bash
java -jar lib/antlr-4.13.2-complete.jar -Dlanguage=Java -Xexact-output-dir -o gen grammar/JavaScriptLexer.g4
java -jar lib/antlr-4.13.2-complete.jar -Dlanguage=Java -Xexact-output-dir -o gen -lib gen grammar/JavaScriptParser.g4
javac --release 17 -cp lib/antlr-4.13.2-complete.jar -d output/classes gen/*.java driver/*.java
java -cp lib/antlr-4.13.2-complete.jar:output/classes ParserMain tests/valid/precedence.js
```

---

## 4. Output Format

### Valid program → LISP-style parse tree

`ParserMain` prints ANTLR's `toStringTree` (rule names as inner nodes, token text as leaves),
followed by a zero-error summary. Example for a file containing `var a1 = 1 + 2 * 3;`:

```
--- Parse Tree ---
(program (statement (variableStatement (variableDeclaration var (bindingTarget (identifier a1) = (expression (expression (primary (literal (numericLiteral 1)))) + (expression (expression (primary (literal (numericLiteral 2)))) * (expression (primary (literal (numericLiteral 3)))))))) (eos ;))) <EOF>)
--- Errors: 0 ---
```

Read the nesting as precedence: `2 * 3` is a subtree of the `+` expression → `1 + (2 * 3)`.

### Invalid program → positioned errors, no tree

```
--- Errors: N ---
Error at line:column message
```

- Columns are **1-based** (same convention as phase 1).
- **Lexical and syntax errors are merged into one list, sorted by line:column.**
- The tree is printed only when the program has **zero** errors.

Excerpt from `tests/expected/parser_errors.out`:

```
--- Errors: 11 ---
Error at 2:5 mismatched input '=' expecting {'static', 'async', 'of', '{', LBRACKET, IDENTIFIER}
Error at 3:4 mismatched input ')' expecting '('
Error at 6:7 missing '(' at 'true'
Error at 9:15 missing ')' at ';'
```

---

## 5. Grammar Design

### 5.1 Two-grammar setup

`JavaScriptParser.g4` is a pure **parser grammar**:

```antlr
parser grammar JavaScriptParser;
options { tokenVocab = JavaScriptLexer; }
```

It imports the lexer's token vocabulary, so every parser rule references the exact token
names from phase 1 (`LOGICAL_AND`, `TEMPLATE_EXPR_END`, `POWER`, …). The lexer needed
**no changes**.

### 5.2 Statements — specific before general

`program : statement* EOF ;` and `statement` lists 21 alternatives ordered from most specific
to most general, with `expressionStatement` **last**. This is ANTLR's ambiguity rule at work:
when input fits two alternatives, the earlier one wins.

- `function f(){}` matches both a declaration and a function *expression* statement →
  the declaration (listed first) wins.
- `{ … }` at statement position is always a **block**, never an object literal
  (matches JavaScript).
- `let x = 5` is a declaration; `let` is reserved in the parser, so `let = 5` is a syntax
  error (required by the assignment).

### 5.3 One direct left-recursive expression rule

All precedence lives in a **single** rule, `expression`, with 34 labeled alternatives.
Alternative order = precedence, strongest first. `<assoc=right>` marks right-associative
operators. The comma operator lives in `expressionSequence` *outside* `expression`, which
keeps `f(a, b)` unambiguous (arguments are comma-separated assignment-level expressions).

| Level | Operators | Assoc | Grammar alternative(s) |
|---|---|---|---|
| 1 | primaries, `a.b`, `a[i]`, `a(…)`, `a?.b`, `a?.[i]`, `a?.(…)`, tagged templates, `new`, `new.target`, `import(…)`, arrows | left | `#primaryExpression` … `#optionalCallExpression`, arrow alts |
| 2 | `i++` `i--` (same line only) | — | `#postfixExpression` |
| 3 | `+ - ! ~ typeof void delete` (prefix), `++ --` (prefix), `await` | right | `#unaryExpression`, `#unaryWordExpression`, `#prefixExpression`, `#awaitExpression` |
| 4 | `**` | **right** | `#powerExpression` |
| 5 | `* / %` | left | `#multiplicativeExpression` |
| 6 | `+ -` | left | `#additiveExpression` |
| —* | `<< >> >>>` | left | `#shiftExpression` |
| 7 | `< > <= >= in instanceof` | left | `#relationalExpression` |
| 8 | `== != === !==` | left | `#equalityExpression` |
| —* | `&` | left | `#bitAndExpression` |
| —* | `^` | left | `#bitXorExpression` |
| —* | `\|` | left | `#bitOrExpression` |
| 9 | `&&` | left | `#logicalAndExpression` |
| 10 | `\|\|` `??` | left | `#logicalOrExpression` |
| 11 | `? :` | **right** | `#ternaryExpression` |
| —* | `yield` `yield*` | right | `#yieldExpression` |
| 12 | `= += -= *= /= %= **= <<= >>= >>>= &= \|= ^= &&= \|\|= ??=` (16 ops) | **right** | `#assignmentExpression` |
| lowest | `,` | left | `expressionSequence` (separate rule) |

\* Rows marked — are operators the assignment table omits; they are inserted at their
**real JavaScript positions** because the lexer already tokenizes them and the test
programs use them.

Verified results (see `tests/valid/precedence.js`):

| Expression | Tree grouping | Value |
|---|---|---|
| `2 ** 3 ** 2` | `2 ** (3 ** 2)` | 512 |
| `8 / 4 / 2` | `(8 / 4) / 2` | 1 |
| `10 - 4 - 3` | `(10 - 4) - 3` | 3 |
| `p ? 1 : q ? 2 : 3` | `p ? 1 : (q ? 2 : 3)` | — |
| `x = y = 3` | `x = (y = 3)` | — |
| `u && !v` | `u && (!v)` | — |
| `a.b[0](1).c` | `((((a.b)[0])(1)).c)` | — |
| `typeof x === "s"` | `(typeof x) === "s"` | — |

### 5.4 Automatic Semicolon Insertion (ASI) — no lexer changes

The lexer **skips** whitespace including newlines, so the parser receives no newline tokens.
But every token still carries its **line number**, so ASI is implemented with two semantic
predicates in `@members`:

```java
lineGapAhead()   // next token is '}' / EOF, or starts on a later line than the last token
sameLineAhead()  // next token is on the same line as the last token
```

- `eos : SEMICOLON | {lineGapAhead()}? ;` — a statement ends at `;`, `}`, EOF, or a line gap.
- **Restricted productions** use `sameLineAhead()`:
  `return` / `break` / `continue` take an operand only on the same line;
  `throw` requires a same-line operand; `yield`'s operand is same-line-gated;
  postfix `++` / `--` apply only on the same line.

| Input | Result |
|---|---|
| `var a = 1` ⏎ `var b = 2` | two declarations (ASI) |
| `a` ⏎ `++b` | `a;` then `++b;` (postfix blocked across lines) |
| `return` ⏎ `x` | `return;` then `x;` |
| `x = 1 +` ⏎ `2` | one statement — expressions continue across lines |
| `a = b` ⏎ `(c)` | one statement `a = b(c)` — a call can continue (JS behavior) |
| `a = 1 b = 2` (same line) | **syntax error** — no ASI without a line gap |

Because this is parser-side only, **phase 1's output is unaffected**.

### 5.5 Contextual keywords

- Reserved in the parser: `let`, `enum`, `await`, `yield`
  (makes `let = 5` an error and `await x` / `yield 1` unambiguous).
- Usable as identifiers: `of`, `async`, `static` (e.g. `let of = 1`, `async(x)` calls).
- **Every** keyword is a valid property name: `a.if`, `obj.yield`, `{ class: 1 }`.
- `as` / `from` (modules) and `get` / `set` (accessors) are plain identifiers recognized by
  text predicates (`isWord("get")` etc.), so `{ get: 1 }` and `{ get(){}}` still work as
  ordinary properties/methods.

### 5.6 Cooperation with the lexer

- **Regex vs division** is already decided lexer-side (`regexAllowed` state): the parser
  simply consumes `REGEX_LITERAL` as a primary and `DIV` as an operator.
- **Templates** arrive as multiple tokens; the parser reassembles them:
  `TEMPLATE_START templatePart* TEMPLATE_END`, where a part is `TEMPLATE_TEXT` or
  `TEMPLATE_EXPR_START expressionSequence TEMPLATE_EXPR_END`. The lexer's brace-depth
  tracking guarantees `TEMPLATE_EXPR_END` fires correctly even with object literals and
  nested templates inside `${ … }`.
- **Comments and lexical error tokens** live on the `COMMENTS` / `ERRORS` channels and are
  invisible to the parser (default-channel `CommonTokenStream`).

### 5.7 Ambiguity resolution highlights

- **Arrow vs parenthesized expression:** `(x) => x` vs `(x) + 1` — ANTLR's adaptive
  prediction simulates past `)` to the `=>` (or its absence) and picks the right alternative.
- **`{}` after an arrow** is a block body (JS behavior); an object body needs parens:
  `() => ({ ok: true })`.
- **for-in / for-of / classic for** share one `forControl` decision. Prediction disambiguates:
  `for (a in b; …)` is a classic for whose initializer contains an `in` expression,
  while `for (a in b)` is a for-in.
- **Dangling else** binds to the nearest `if` (greedy optional, standard ANTLR behavior).

---

## 6. Supported Language Constructs

**Declarations & statements**
- `var` / `let` / `const`, multiple declarators, initializers
- Destructuring: array & object patterns, defaults, rest, holes (`[a, , b]`, `{a: x = 1}`)
- Expression & assignment statements (all 16 assignment operators), blocks, empty `;`,
  labeled statements, `debugger`, `with`

**Control flow**
- `if / else if / else`, `while`, `do … while`, `for`, `for…in`, `for…of`, `for await…of`
- `switch` with fall-through cases and `default`
- `break` / `continue` (with labels), `return`, `throw`
- `try / catch / finally`, optional catch binding (`catch { }`)

**Functions — every variation**
- Declarations & expressions (named / **anonymous**)
- **IIFEs**: `(function(){ … })()`, `(() => { … })()`
- **Higher-order** usage: functions as arguments/returns (`map(n => n*2)`, `applyTwice(f, v)`)
- **Async** functions, **generators** (`function*`), **async generators**
- **Arrows**: single-param, parenthesized, async, default/rest/destructured params,
  expression or block bodies
- Object & class **methods**, **getters/setters**, generator methods, async methods

**Classes**
- Declarations & expressions, `extends`, constructor, instance/static methods,
  static accessors, class fields, empty elements

**Expressions & literals**
- Full operator set incl. shifts, bitwise, `in` / `instanceof`, `??`, optional chaining
  (`.`, `[]`, `()` forms), `new`, `new.target`, dynamic `import()`, tagged templates,
  spread in calls/arrays/objects, comma sequences
- Numbers: integer, float, hex, octal (`0o`), binary (`0b`), BigInt (`123n`)
- Strings (both quotes), regex literals, `true` / `false` / `null` / `this` / `super`
- Arrays (holes, spread), objects (shorthand, computed keys, methods, spread)
- Template literals incl. nested templates and interpolations

**Modules (basic forms)**
- `import 'm'`, default / named / namespace / mixed imports, `as` aliasing
- `export` declarations, named exports, `export *`, re-exports, `export default`

**ASI** — semicolon-less programs parse correctly (see §5.4).

---

## 7. Error Reporting

Two layers, one merged list:

1. **Lexical** (phase 1 machinery, unchanged): invalid characters and unterminated
   strings/templates/comments/regexes go to the `ERRORS` channel; escape problems are
   reported through the lexer's error listener. `ParserMain` harvests both from the full
   token list after parsing — the parser itself never sees that channel.
2. **Syntax**: ANTLR's default error strategy recovers and keeps parsing (so one file can
   report several errors); a custom listener formats each as `Error at line:col message`.

Examples (all verified):

| Input | Message |
|---|---|
| `let = 5;` | `mismatched input '=' expecting {…IDENTIFIER}` |
| `if )x` | `mismatched input ')' expecting '('` |
| `while true { }` | `missing '(' at 'true'` |
| `var y = (1 + 2;` | `missing ')' at ';'` |
| `var d = 5 @ 3;` | lexical `Invalid or unexpected token '@'` **and** syntax error at `3` |

Unterminated-template errors point at the **opening backtick**, exactly like phase 1.

---

## 8. Testing

| File | Purpose | Expected result |
|---|---|---|
| `tests/valid/input.js` | Entire phase-1 suite promoted to a parser test | 0 errors + tree |
| `tests/valid/template.js` | Template escape sequences | 0 errors + tree |
| `tests/valid/precedence.js` | 15 precedence/associativity probes | 0 errors + tree (shapes verified) |
| `tests/valid/functions.js` | All function variations | 0 errors + tree |
| `tests/valid/statements.js` | Blocks, loops, switch, try, labels, ASI, classes, destructuring, modules-adjacent forms | 0 errors + tree |
| `tests/errors/errors.js` | Lexical errors + parser recovery | 10 errors (7 lexical + 3 syntax) |
| `tests/errors/errors_template.js` | Unterminated template | 2 errors |
| `tests/errors/parser_errors.js` | Valid tokens in invalid positions | 11 errors |

Workflow:

```bash
scripts/build.sh
scripts/test-parser.sh --update   # snapshot expected outputs once
scripts/test-parser.sh            # PASS/FAIL per file + summary
```

Expected snapshots for `precedence`, `parser_errors`, `errors`, and `errors_template` are
provided; the four large valid-file trees are generated by `--update` (deterministic with
ANTLR 4.13.2). To add a test: drop a `.js` file into `tests/valid` or `tests/errors`, run
`--update`, inspect the snapshot, commit.

**Verification status:** the delivered grammar + driver were generated (zero warnings),
compiled (Java 17), and run against all 8 files plus targeted ASI/for/import probes under
ANTLR 4.13.2 — all valid files parse with 0 errors; all error files report correctly
positioned errors; all 15 precedence tree shapes were checked by hand.

---

## 9. Design Decisions & Deviations from Real JS

These are intentional, documented choices — the parser is a **syntax-only superset** of the
assignment's requirements:

1. **`-2 ** 2` parses as `(-2) ** 2`.** The assignment's table puts unary above `**`, and the
   single-left-recursive-rule requirement makes JS's special rejection of unparenthesized
   unary-before-`**` awkward. Real JS rejects this expression; we follow the table.
2. **`??` may mix with `&&` / `||` without parentheses.** Real JS requires parens; we accept
   the mix at the same precedence level (permissive).
3. **`let`, `enum`, `await`, `yield` are reserved words** in the parser. Required so
   `let = 5` is a syntax error; also removes `await x` / `yield 1` ambiguity. Consequence:
   `var await = 1` is rejected (fine — it's reserved in async/module code anyway).
4. **`yield x = 5` parses as `(yield x) = 5`** (permissive, rare in practice).
5. **No semantic analysis.** Syntactically fine but semantically invalid programs are
   accepted: `const x;`, `break` outside a loop, `return` outside a function, duplicate
   parameter names, etc. That is the parser's job boundary.
6. **Error messages use ANTLR's default strategy** — understandable (`missing '(' at …`),
   though some include long "expecting {…}" token sets. Recovery can cascade one bad token
   into a few messages; this is normal ANTLR behavior.

---

## 10. Known Limitations

Mostly inherited from the phase-1 lexer (documented, not "fixed" silently):

1. **Regex after a block `}`**: `if (x) {} /re/.test(s)` — the lexer's heuristic emits `DIV`
   after `RBRACE`, so the regex mis-lexes. (Regex after `if (x)` works correctly.)
2. **`?.` before a digit**: `a ?.5 : b` lexes `?.` as optional chaining instead of `?` + `.5`.
3. **No legacy octal**: `0777` lexes as two integers → syntax error (use `0o777`).
4. **ASCII identifiers only**: no Unicode letters in names.
5. **No `#private` fields or decorators**: `#` / `@` are invalid characters to the lexer.
6. **Same-line `export default function f(){} var x`** needs a `;` or newline between them
   (minor ASI edge around export-default declarations).

---

## 11. Lexer vs Parser — Conceptual Notes

| Aspect | Lexer (phase 1) | Parser (phase 2) |
|---|---|---|
| Output | Flat sequence of independent tokens | Hierarchical parse tree |
| Described by | Regex patterns (longest match, then first rule) | Recursive grammar rules |
| Ordering means | Breaks ties between equal-length tokens (keywords before identifiers) | Alternative order = operator precedence; resolves ambiguity |
| Error means | A character no token rule matches (`@`) | Valid tokens in an invalid position (`let = 5`, `if )x`) |
| Failure mode | Local, per-word | A statement can have several possible trees — ambiguity must be resolved deliberately |

Example: the lexer sees `1 + 2 * 3` as five equal tokens; the parser must build
`1 + (2 * 3)` — which it does here because `#multiplicativeExpression` is listed above
`#additiveExpression` in the single `expression` rule.

---

## 12. Troubleshooting

| Symptom | Fix |
|---|---|
| `error(114): cannot find tokens file JavaScriptLexer.tokens` | Generate the **lexer first**, and generate the parser with `-lib gen` (build.sh already does both, in order). |
| `javac`/`java` can't find the runtime jar | The scripts point at `~/.m2/repository/org/antlr/antlr4-runtime/4.13.2/antlr4-runtime-4.13.2.jar`. Either place the jar there, or change `JAR` in the scripts to `lib/antlr-4.13.2-complete.jar` (it contains the runtime). |
| ANTLR tool/runtime version mismatch warnings | Keep **both** at 4.13.2 (tool jar in `lib/`, runtime jar in the scripts). |
| `Run scripts/build.sh first` | You ran a runner before building. |
| Tests FAIL after editing the grammar | Expected trees changed — review the diff, then re-snapshot with `--update` intentionally. |
| Windows | Use Git Bash/WSL for the scripts; if invoking `java` manually, the classpath separator is `;` not `:`. |

---

## 13. References

- MDN — *Operator precedence*: https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Operators/Operator_precedence
- ECMAScript® Language Specification (ECMA-262): https://tc39.es/ecma262/
- ANTLR 4 documentation — left recursion, parser grammars & `tokenVocab`, semantic predicates: https://github.com/antlr/antlr4/blob/master/doc/index.md
- T. Parr, *The Definitive ANTLR 4 Reference*
