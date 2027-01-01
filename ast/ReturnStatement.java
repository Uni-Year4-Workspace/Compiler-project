package ast;

import org.antlr.v4.runtime.Token;

public class ReturnStatement extends Statement {
    private final Expression argument;

    public ReturnStatement(Token token, Expression argument) {
        super(token);
        this.argument = argument;
    }

    public Expression getArgument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ReturnStatement", "argument", argument);
    }
}
