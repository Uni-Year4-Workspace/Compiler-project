import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import gen.JavaScriptLexer;
import gen.JavaScriptParser;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Token;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ast.*;

/**
 * AstTree يطبع شجرة الـ AST (Abstract Syntax Tree) لملف JavaScript.
 *
 * الاستخدام:
 *   java -cp "lib/antlr-4.13.2-complete.jar:output/classes" driver.AstTree [ملف_جافاسكربت]
 *
 * إذا لم يُحدد ملف، يتم استخدام الملف الافتراضي: tests/valid/input.js
 */
public class AstTree {

    private record Err(int line, int col, String message) {}

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: AstTree <input.js|input.mjs>");
            System.exit(1);
        }
        String file = args[0];

        CharStream input;
        try {
            input = CharStreams.fromPath(Path.of(file));
        } catch (IOException e) {
            System.err.println("Error: cannot read input file " + file + ": " + e.getMessage());
            System.exit(1);
            return;
        }

        JavaScriptLexer lexer = new JavaScriptLexer(input);
        Map<String, Err> lexical = new LinkedHashMap<>();
        lexer.removeErrorListeners();
        lexer.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                    int line, int charPositionInLine, String msg,
                                    RecognitionException e) {
                lexical.putIfAbsent(line + ":" + charPositionInLine,
                        new Err(line, charPositionInLine, msg));
            }
        });
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();
        for (Token token : tokens.getTokens()) {
            if (token.getChannel() == JavaScriptLexer.ERRORS) {
                lexical.putIfAbsent(token.getLine() + ":" + token.getCharPositionInLine(),
                        new Err(token.getLine(), token.getCharPositionInLine(), describe(token)));
            }
        }
        if (!lexical.isEmpty()) {
            reportErrors("Lexical errors", new ArrayList<>(lexical.values()));
            System.exit(1);
        }

        JavaScriptParser parser = new JavaScriptParser(tokens);
        List<Err> syntax = new ArrayList<>();
        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                    int line, int charPositionInLine, String msg,
                                    RecognitionException e) {
                syntax.add(new Err(line, charPositionInLine, msg));
            }
        });

        boolean module = file.toLowerCase().endsWith(".mjs");
        ParseTree tree = module ? parser.moduleProg() : parser.prog();

        if (!syntax.isEmpty()) {
            reportErrors("Syntax errors", syntax);
            System.exit(1);
        }

        AstNode ast = new AstBuildingVisitor().visit(tree);

        System.out.println(ast.prettyPrint(""));
    }

    private static void reportErrors(String title, List<Err> errors) {
        Map<String, Err> unique = new LinkedHashMap<>();
        for (Err e : errors) {
            unique.putIfAbsent(e.line() + ":" + e.col() + ":" + e.message(), e);
        }
        List<Err> sorted = new ArrayList<>(unique.values());
        sorted.sort(Comparator.comparingInt(Err::line).thenComparingInt(Err::col));
        System.err.println(title + " (" + sorted.size() + "):");
        for (Err e : sorted) {
            System.err.println("  " + e.line() + ":" + e.col() + " " + e.message());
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
                return "Invalid or unexpected token " + token.getText();
        }
    }

}
