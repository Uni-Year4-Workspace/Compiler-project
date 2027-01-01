package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class CallExpression extends Expression {
    private final Expression callee;
    private final List<AstNode> arguments;

    public CallExpression(Token token, Expression callee, List<AstNode> arguments) {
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
        return tree(indent, "CallExpression", "callee", callee, "arguments", arguments);
    }
}
