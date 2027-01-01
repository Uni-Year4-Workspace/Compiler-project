package ast;

import org.antlr.v4.runtime.Token;

/**
 * نمط ربط (binding pattern): مصفوفة أو كائن.
 */
public abstract class BindingPattern extends AstNode {

    protected BindingPattern(Token token) {
        super(token);
    }

}
