package ast;

import org.antlr.v4.runtime.Token;

public class YieldExpression extends Expression {
    private final boolean delegate;
    private final Expression argument;

    public YieldExpression(Token token, boolean delegate, Expression argument) {
        super(token);
        this.delegate = delegate;
        this.argument = argument;
    }

    public boolean isDelegate() {
        return delegate;
    }

    public Expression getArgument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "YieldExpression" + (delegate ? " [delegate=true]" : "") + "", "argument", argument);
    }
}
