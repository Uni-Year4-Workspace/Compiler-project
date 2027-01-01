package ast;

import org.antlr.v4.runtime.Token;

/**
 * معلمة دالة واحدة: bindingElement
 */
public class FormalParameter extends AstNode {

    private final BindingElement bindingElement;

    public FormalParameter(Token token, BindingElement bindingElement) {
        super(token);
        this.bindingElement = bindingElement;
    }

    public BindingElement getBindingElement() {
        return bindingElement;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "FormalParameter", "bindingElement", bindingElement);
    }
}
