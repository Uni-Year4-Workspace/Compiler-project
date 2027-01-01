package ast;

import org.antlr.v4.runtime.Token;

/**
 * قاعدة أساسية لكل إعلانات JavaScript في AST (const, let, var, function, class, import, export).
 */
public abstract class Declaration extends AstNode {

    protected Declaration(Token token) {
        super(token);
    }

}
