package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * تعبير مؤشر اختياري: obj?.[expr]
 */
public class OptionalIndexExpression extends Expression {

    private final Expression object;
    private final List<Expression> indices;

    public OptionalIndexExpression(Token token, Expression object, List<Expression> indices) {
        super(token);
        this.object = object;
        this.indices = indices;
    }

    public Expression getObject() {
        return object;
    }

    public List<Expression> getIndices() {
        return indices;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "OptionalIndexExpression", "object", object, "indices", indices);
    }
}
