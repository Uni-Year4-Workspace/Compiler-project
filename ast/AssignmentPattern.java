package ast;

import org.antlr.v4.runtime.Token;

public class AssignmentPattern extends AstNode {
    private final AstNode left;
    private final AstNode right;

    public AssignmentPattern(Token token, AstNode left, AstNode right) {
        super(token);
        this.left = left;
        this.right = right;
    }

    public AstNode getLeft() {
        return left;
    }

    public AstNode getRight() {
        return right;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "AssignmentPattern", "left", left, "right", right);
    }
}
