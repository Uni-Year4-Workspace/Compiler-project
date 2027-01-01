import org.antlr.v4.runtime.*;
import gen.JavaScriptLexer;
import gen.JavaScriptParser;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.Trees;

import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.*;

public class ParserMain {

    private static class Err {
        final int line, col;
        final String msg;

        Err(int line, int col, String msg) {
            this.line = line;
            this.col = col;
            this.msg = msg;
        }
    }

    private static String pos(int line, int col) {
        return line + ":" + col;
    }

    public static void main(String[] args) throws Exception {
        String path = args.length > 0 ? args[0] : "tests/valid/template.js";
        JavaScriptLexer lexer =
                new JavaScriptLexer(CharStreams.fromPath(Paths.get(path), StandardCharsets.UTF_8));

        Map<String, String> reported = new LinkedHashMap<String, String>();
        lexer.removeErrorListeners();
        lexer.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> r, Object sym, int line, int col,
                                    String msg, RecognitionException e) {
                String key = line + ":" + (col + 1);
                if (!reported.containsKey(key)) reported.put(key, msg);
            }
        });

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();
        List<Err> lexicalErrors = new ArrayList<Err>();
        Set<String> used = new HashSet<String>();
        for (Token token : tokens.getTokens()) {
            if (token.getChannel() != JavaScriptLexer.ERRORS) continue;

            int line = token.getLine();
            int col = token.getCharPositionInLine() + 1;
            String key = line + ":" + col;
            String msg = reported.get(key);
            if (msg != null) {
                used.add(key);
            } else {
                msg = describe(token);
            }
            lexicalErrors.add(new Err(line, col, msg));
        }

        for (Map.Entry<String, String> entry : reported.entrySet()) {
            if (used.contains(entry.getKey())) continue;
            String[] position = entry.getKey().split(":");
            lexicalErrors.add(new Err(
                    Integer.parseInt(position[0]),
                    Integer.parseInt(position[1]),
                    entry.getValue()));
        }
        sortErrors(lexicalErrors);

        System.out.println("--- Lexical Errors: " + lexicalErrors.size() + " ---");
        printErrors(lexicalErrors);
        if (!lexicalErrors.isEmpty()) {
            System.out.println("--- Parsing skipped: lexical errors must be fixed first ---");
            return;
        }

        JavaScriptParser parser = new JavaScriptParser(tokens);
        List<Err> syntaxErrors = new ArrayList<Err>();
        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> r, Object sym, int line, int col,
                                    String msg, RecognitionException e) {
                syntaxErrors.add(new Err(line, col + 1, msg));
            }
        });

        ParseTree tree = path.toLowerCase(Locale.ROOT).endsWith(".mjs")
                ? parser.moduleProg()
                : parser.prog();
        sortErrors(syntaxErrors);
        System.out.println("--- Parse Tree ---");
        printTree(tree, parser);
        System.out.println("--- Syntax Errors: " + syntaxErrors.size() + " ---");
        printErrors(syntaxErrors);
        System.out.println(syntaxErrors.isEmpty()
                ? "--- Parse successful ---"
                : "--- Parse failed ---");
    }

    private static void printTree(ParseTree tree, JavaScriptParser parser) {
        System.out.println(escapeNodeText(Trees.getNodeText(tree, parser)));
        for (int i = 0; i < tree.getChildCount(); i++) {
            printTree(tree.getChild(i), parser, "", i == tree.getChildCount() - 1);
        }
    }

    private static void printTree(ParseTree tree, JavaScriptParser parser,
                                  String prefix, boolean isLast) {
        System.out.println(prefix + (isLast ? "└── " : "├── ")
                + escapeNodeText(Trees.getNodeText(tree, parser)));

        String childPrefix = prefix + (isLast ? "    " : "│   ");
        for (int i = 0; i < tree.getChildCount(); i++) {
            printTree(tree.getChild(i), parser, childPrefix,
                    i == tree.getChildCount() - 1);
        }
    }

    private static String escapeNodeText(String text) {
        return text.replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static void sortErrors(List<Err> errors) {
        Collections.sort(errors, new Comparator<Err>() {
            @Override
            public int compare(Err a, Err b) {
                return a.line != b.line
                        ? Integer.compare(a.line, b.line)
                        : Integer.compare(a.col, b.col);
            }
        });
    }

    private static void printErrors(List<Err> errors) {
        for (Err error : errors) {
            System.out.println("Error at " + pos(error.line, error.col) + " " + error.msg);
        }
    }

    private static String describe(Token token) {
        switch (token.getType()) {
            case JavaScriptLexer.UNTERMINATED_STRING:
                return "Invalid or unexpected token: unterminated string literal";
            case JavaScriptLexer.UNTERMINATED_TEMPLATE:
                return "Invalid or unexpected token: unterminated template literal";
            case JavaScriptLexer.UNTERMINATED_COMMENT:
                return "Invalid or unexpected token: unterminated multi-line comment";
            case JavaScriptLexer.UNTERMINATED_REGEX:
                return "Invalid or unexpected token: unterminated regular expression literal";
            case JavaScriptLexer.INVALID_ESCAPE:
                return "Invalid or unexpected token: invalid escape sequence";
            default:
                return "Invalid or unexpected token '" + token.getText() + "'";
        }
    }
}
