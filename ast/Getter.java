package ast;

import org.antlr.v4.runtime.Token;

/**
 * getter: get propertyName () { body }
 */
public class Getter extends ClassElement {

    private final String propertyName;
    private final BlockStatement body;

    public Getter(Token token, String propertyName, BlockStatement body) {
        super(token);
        this.propertyName = propertyName;
        this.body = body;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public BlockStatement getBody() {
        return body;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "Getter" + (propertyName != null ? " [propertyName=" + propertyName + "]" : "") + "", "body", body);
    }
}
