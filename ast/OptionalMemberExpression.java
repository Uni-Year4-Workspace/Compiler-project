package ast;

import org.antlr.v4.runtime.Token;

/**
 * تعبير عضو اختياري: obj?.prop
 */
public class OptionalMemberExpression extends Expression {

    private final Expression object;
    private final String property;

    public OptionalMemberExpression(Token token, Expression object, String property) {
        super(token);
        this.object = object;
        this.property = property;
    }

    public Expression getObject() {
        return object;
    }

    public String getProperty() {
        return property;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "OptionalMemberExpression" + (property != null ? " [property=" + property + "]" : "") + "", "object", object);
    }
}
