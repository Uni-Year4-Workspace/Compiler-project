package ast;

import org.antlr.v4.runtime.Token;

/**
 * بند catch: catch (bindingTarget)? block
 */
public class CatchClause extends AstNode {

    private final AstNode param;
    private final BlockStatement block;

    public CatchClause(Token token, AstNode param, BlockStatement block) {
        super(token);
        this.param = param;
        this.block = block;
    }

    public AstNode getParam() {
        return param;
    }

    public BlockStatement getBlock() {
        return block;
    }

    public boolean hasBinding() {
        return param != null;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "CatchClause", "param", param, "block", block);
    }
}
