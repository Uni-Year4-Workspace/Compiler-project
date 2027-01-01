package ast;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.Token;

/**
 * قاعدة أساسية لكل عقدة في الشجرة المجردة للبناء (AST).
 * كل عقدة تحتفظ بالرمز (Token) الذي came منها في البايزر
 * لتحديد موقعها في الكود المصدري (سطر وعمود).
 */
public abstract class AstNode {

    private final Token token;

    public AstNode(Token token) {
        this.token = token;
    }

    public Token getToken() {
        return token;
    }

    public int getLine() {
        return token != null ? token.getLine() : -1;
    }

    public int getColumn() {
        return token != null ? token.getCharPositionInLine() + 1 : -1;
    }

    /**
     * تقبل الزائر لتمر على هذه العقدة (Visitor pattern).
     */

    public abstract String prettyPrint(String indent);

    /** Renders label plus ordered field children as a box tree. Pairs are
     *  (fieldName, child); child may be an AstNode, a List of nodes (label
     *  repeated per item), or null (omitted). */
    protected final String tree(String indent, String label, Object... pairs) {
        List<Object[]> entries = new ArrayList<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            String field = (String) pairs[i];
            Object child = pairs[i + 1];
            if (child instanceof List<?> list) {
                for (Object item : list) if (item instanceof AstNode n) entries.add(new Object[]{field, n});
            } else if (child instanceof AstNode n) {
                entries.add(new Object[]{field, n});
            }
        }
        StringBuilder sb = new StringBuilder(label);
        for (int i = 0; i < entries.size(); i++) {
            boolean last = i == entries.size() - 1;
            AstNode child = (AstNode) entries.get(i)[1];
            sb.append("\n").append(indent)
              .append(last ? "\u2514\u2500\u2500 " : "\u251c\u2500\u2500 ")
              .append(entries.get(i)[0]).append(": ")
              .append(child.prettyPrint(indent + (last ? "    " : "\u2502   ")));
        }
        return sb.toString();
    }
}
