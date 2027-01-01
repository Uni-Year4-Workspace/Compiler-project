package ast;

import org.antlr.v4.runtime.Token;

/**
 * setter: set propertyName (param) { body }
 */
public class Setter extends ClassElement {

    private final String propertyName;
    private final String parameterName;
    private final BlockStatement body;

    public Setter(Token token, String propertyName, String parameterName, BlockStatement body) {
        super(token);
        this.propertyName = propertyName;
        this.parameterName = parameterName;
        this.body = body;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public String getParameterName() {
        return parameterName;
    }

    public BlockStatement getBody() {
        return body;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "Setter" + (propertyName != null ? " [propertyName=" + propertyName + "]" : "") + "" + (parameterName != null ? " [parameterName=" + parameterName + "]" : "") + "", "body", body);
    }
}
