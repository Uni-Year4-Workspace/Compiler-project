package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * نمط ربط للكائن: { property? (, property?)* ,? }
 */
public class ObjectPattern extends BindingPattern {

    private final List<BindingProperty> properties;

    public ObjectPattern(Token token, List<BindingProperty> properties) {
        super(token);
        this.properties = properties;
    }

    public List<BindingProperty> getProperties() {
        return properties;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ObjectPattern", "properties", properties);
    }
}
