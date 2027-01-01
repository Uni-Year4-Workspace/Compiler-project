package ast;

import org.antlr.v4.runtime.Token;

public class MemberExpression extends Expression {
    private final Expression object;
    private final AstNode property;
    private final boolean computed;

    public MemberExpression(Token token, Expression object, AstNode property, boolean computed) {
        super(token);
        this.object = object;
        this.property = property;
        this.computed = computed;
    }

    public Expression getObject() {
        return object;
    }

    public AstNode getProperty() {
        return property;
    }

    public boolean isComputed() {
        return computed;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "MemberExpression [computed=" + computed + "]", "object", object, "property", property);
    }
}
