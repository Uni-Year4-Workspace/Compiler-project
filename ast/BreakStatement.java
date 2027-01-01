package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان break: break identifier? ;
 */
public class BreakStatement extends Statement {

    private final String label;

    public BreakStatement(Token token, String label) {
        super(token);
        this.label = label;
    }

    public String getLabel() {
        return label;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "BreakStatement" + (label != null ? " [label=" + label + "]" : "") + "");
    }
}
