package ast;

import org.antlr.v4.runtime.Token;

public class IfStatement extends Statement {
    private final Expression test;
    private final Statement consequent;
    private final Statement alternate;

    public IfStatement(Token token, Expression test, Statement consequent, Statement alternate) {
        super(token);
        this.test = test;
        this.consequent = consequent;
        this.alternate = alternate;
    }

    public Expression getTest() {
        return test;
    }

    public Statement getConsequent() {
        return consequent;
    }

    public Statement getAlternate() {
        return alternate;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "IfStatement", "test", test, "consequent", consequent, "alternate", alternate);
    }
}
