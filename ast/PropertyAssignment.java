package ast;

import org.antlr.v4.runtime.Token;

/**
 * تعيين خاصية في الكائن: name : expr | getter | setter | method | ... expr | identifier (= expr)?
 */
public class PropertyAssignment extends AstNode {

    private final String propertyName;
    private final Expression expression;
    private final Getter getter;
    private final Setter setter;
    private final MethodDefinition method;
    private final boolean spread;
    private final Expression init;

    public PropertyAssignment(Token token, String propertyName, Expression expression) {
        super(token);
        this.propertyName = propertyName;
        this.expression = expression;
        this.getter = null;
        this.setter = null;
        this.method = null;
        this.spread = false;
        this.init = null;
    }

    public PropertyAssignment(Token token, Getter getter) {
        super(token);
        this.propertyName = null;
        this.expression = null;
        this.getter = getter;
        this.setter = null;
        this.method = null;
        this.spread = false;
        this.init = null;
    }

    public PropertyAssignment(Token token, Setter setter) {
        super(token);
        this.propertyName = null;
        this.expression = null;
        this.getter = null;
        this.setter = setter;
        this.method = null;
        this.spread = false;
        this.init = null;
    }

    public PropertyAssignment(Token token, MethodDefinition method) {
        super(token);
        this.propertyName = null;
        this.expression = null;
        this.getter = null;
        this.setter = null;
        this.method = method;
        this.spread = false;
        this.init = null;
    }

    public PropertyAssignment(Token token, boolean spread, Expression expression) {
        super(token);
        this.propertyName = null;
        this.expression = expression;
        this.getter = null;
        this.setter = null;
        this.method = null;
        this.spread = spread;
        this.init = null;
    }

    public PropertyAssignment(Token token, String propertyName, Expression expression, Expression init) {
        super(token);
        this.propertyName = propertyName;
        this.expression = expression;
        this.getter = null;
        this.setter = null;
        this.method = null;
        this.spread = false;
        this.init = init;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public Expression getExpression() {
        return expression;
    }

    public Getter getGetter() {
        return getter;
    }

    public Setter getSetter() {
        return setter;
    }

    public MethodDefinition getMethod() {
        return method;
    }

    public boolean isSpread() {
        return spread;
    }

    public Expression getInit() {
        return init;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "PropertyAssignment" + (propertyName != null ? " [propertyName=" + propertyName + "]" : "") + "" + (spread ? " [spread=true]" : "") + "", "expression", expression, "getter", getter, "setter", setter, "method", method, "init", init);
    }
}
