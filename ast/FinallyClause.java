package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان finally: finally block
 */
public class FinallyClause extends AstNode {

    private final BlockStatement block;

    public FinallyClause(Token token, BlockStatement block) {
        super(token);
        this.block = block;
    }

    public BlockStatement getBlock() {
        return block;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "FinallyClause", "block", block);
    }
}
