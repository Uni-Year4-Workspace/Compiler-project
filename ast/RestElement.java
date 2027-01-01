package ast;

import org.antlr.v4.runtime.Token;

public class RestElement extends AstNode {
    private final AstNode argument;

    public RestElement(Token token, AstNode argument) {
        super(token);
        this.argument = argument;
    }

    public AstNode getArgument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "RestElement", "argument", argument);
    }
}
