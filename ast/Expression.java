package ast;

import org.antlr.v4.runtime.Token;

/**
 * قاعدة أساسية لكل تعبيرات JavaScript في AST.
 */
public abstract class Expression extends AstNode {

    protected Expression(Token token) {
        super(token);
    }

}
