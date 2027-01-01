package ast;

import org.antlr.v4.runtime.Token;

public class AwaitExpression extends Expression {
    private final Expression argument;

    public AwaitExpression(Token token, Expression argument) {
        super(token);
        this.argument = argument;
    }

    public Expression getArgument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "AwaitExpression", "argument", argument);
    }
}
