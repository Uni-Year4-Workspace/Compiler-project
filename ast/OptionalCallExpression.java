package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * استدعاء دالة اختياري: fn?.(args)
 */
public class OptionalCallExpression extends Expression {

    private final Expression callee;
    private final List<AstNode> arguments;

    public OptionalCallExpression(Token token, Expression callee, List<AstNode> arguments) {
        super(token);
        this.callee = callee;
        this.arguments = arguments;
    }

    public Expression getCallee() {
        return callee;
    }

    public List<AstNode> getArguments() {
        return arguments;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "OptionalCallExpression", "callee", callee, "arguments", arguments);
    }
}
