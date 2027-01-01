package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان continue: continue identifier? ;
 */
public class ContinueStatement extends Statement {

    private final String label;

    public ContinueStatement(Token token, String label) {
        super(token);
        this.label = label;
    }

    public String getLabel() {
        return label;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ContinueStatement" + (label != null ? " [label=" + label + "]" : "") + "");
    }
}
