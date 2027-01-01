package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * بيان تعبير: expression ;
 */
public class ExpressionStatement extends Statement {

    private final Expression expression;

    public ExpressionStatement(Token token, Expression expression) {
        super(token);
        this.expression = expression;
    }

    public Expression getExpression() {
        return expression;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ExpressionStatement", "expression", expression);
    }
}
