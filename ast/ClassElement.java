package ast;

import org.antlr.v4.runtime.Token;

/**
 * عنصر 클래س: getter | setter | method | property | ;
 */
public abstract class ClassElement extends AstNode {

    protected ClassElement(Token token) {
        super(token);
    }

}
