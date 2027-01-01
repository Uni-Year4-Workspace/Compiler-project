package ast;

import org.antlr.v4.runtime.Token;

public class ConditionalExpression extends Expression {
    private final Expression test;
    private final Expression consequent;
    private final Expression alternate;

    public ConditionalExpression(Token token, Expression test, Expression consequent, Expression alternate) {
        super(token);
        this.test = test;
        this.consequent = consequent;
        this.alternate = alternate;
    }

    public Expression getTest() {
        return test;
    }

    public Expression getConsequent() {
        return consequent;
    }

    public Expression getAlternate() {
        return alternate;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ConditionalExpression", "test", test, "consequent", consequent, "alternate", alternate);
    }
}
