package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان throw: throw expression ;
 */
public class ThrowStatement extends Statement {

    private final Expression expression;

    public ThrowStatement(Token token, Expression expression) {
        super(token);
        this.expression = expression;
    }

    public Expression getExpression() {
        return expression;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ThrowStatement", "expression", expression);
    }
}
