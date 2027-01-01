package ast;

import org.antlr.v4.runtime.Token;

public class VariableDeclarator extends AstNode {
    private final AstNode id;
    private final AstNode init;

    public VariableDeclarator(Token token, AstNode id, AstNode init) {
        super(token);
        this.id = id;
        this.init = init;
    }

    public AstNode getId() {
        return id;
    }

    public AstNode getInit() {
        return init;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "VariableDeclarator", "id", id, "init", init);
    }
}
