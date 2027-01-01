package ast;

import org.antlr.v4.runtime.Token;

/**
 * Cuerpo دالة السهم/الدالة: { directivePrologue statement* } */
public class ArrowBody extends AstNode {

    private final BlockStatement block;
    private final Expression expression;

    public ArrowBody(Token token, BlockStatement block) {
        super(token);
        this.block = block;
        this.expression = null;
    }

    public ArrowBody(Token token, Expression expression) {
        super(token);
        this.block = null;
        this.expression = expression;
    }

    public BlockStatement getBlock() {
        return block;
    }

    public Expression getExpression() {
        return expression;
    }

    public boolean isBlock() {
        return block != null;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ArrowBody", "block", block, "expression", expression);
    }
}
