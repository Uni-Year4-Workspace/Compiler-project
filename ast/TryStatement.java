package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان try-catch-finally
 */
public class TryStatement extends Statement {

    private final BlockStatement tryBlock;
    private final CatchClause catchClause;
    private final BlockStatement finallyBlock;

    public TryStatement(Token token, BlockStatement tryBlock,
                        CatchClause catchClause, BlockStatement finallyBlock) {
        super(token);
        this.tryBlock = tryBlock;
        this.catchClause = catchClause;
        this.finallyBlock = finallyBlock;
    }

    public BlockStatement getTryBlock() {
        return tryBlock;
    }

    public CatchClause getCatchClause() {
        return catchClause;
    }

    public BlockStatement getFinallyBlock() {
        return finallyBlock;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "TryStatement", "tryBlock", tryBlock, "catchClause", catchClause, "finallyBlock", finallyBlock);
    }
}
