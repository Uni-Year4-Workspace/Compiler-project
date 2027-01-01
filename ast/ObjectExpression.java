package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class ObjectExpression extends Expression {
    private final List<PropertyAssignment> properties;

    public ObjectExpression(Token token, List<PropertyAssignment> properties) {
        super(token);
        this.properties = properties;
    }

    public List<PropertyAssignment> getProperties() {
        return properties;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ObjectExpression", "properties", properties);
    }
}
