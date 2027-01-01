package ast;

import org.antlr.v4.runtime.Token;

public class SpreadElement extends Expression {
    private final Expression argument;

    public SpreadElement(Token token, Expression argument) {
        super(token);
        this.argument = argument;
    }

    public Expression getArgument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "SpreadElement", "argument", argument);
    }
}
