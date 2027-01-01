package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان فارغ: ;
 */
public class EmptyStatement extends Statement {

    public EmptyStatement(Token token) {
        super(token);
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "EmptyStatement");
    }
}
