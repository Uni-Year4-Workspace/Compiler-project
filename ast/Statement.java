package ast;

import org.antlr.v4.runtime.Token;

/**
 * قاعدة أساسية لكل عبارات JavaScript في AST.
 */
public abstract class Statement extends AstNode {

    protected Statement(Token token) {
        super(token);
    }

}
