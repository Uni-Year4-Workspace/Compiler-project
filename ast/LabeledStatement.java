package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان مع تسمية: identifier : statement
 */
public class LabeledStatement extends Statement {

    private final String label;
    private final Statement statement;

    public LabeledStatement(Token token, String label, Statement statement) {
        super(token);
        this.label = label;
        this.statement = statement;
    }

    public String getLabel() {
        return label;
    }

    public Statement getStatement() {
        return statement;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "LabeledStatement" + (label != null ? " [label=" + label + "]" : "") + "", "statement", statement);
    }
}
