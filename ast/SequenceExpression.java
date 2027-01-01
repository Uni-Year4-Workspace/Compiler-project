package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class SequenceExpression extends Expression {
    private final List<Expression> expressions;

    public SequenceExpression(Token token, List<Expression> expressions) {
        super(token);
        this.expressions = expressions;
    }

    public List<Expression> getExpressions() {
        return expressions;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "SequenceExpression", "expressions", expressions);
    }
}
