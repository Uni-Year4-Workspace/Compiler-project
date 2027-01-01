package ast;

import org.antlr.v4.runtime.Token;

/**
 * خاصية ربط في نمط الربط للكائن (object binding pattern).
 * أمثلة: { name }, { name: value }, { ...rest }
 */
public class BindingProperty extends AstNode {

    private final String propertyName; // اسم الخاصية (مثل "name")
    private final BindingElement element; // إذا كانت خاصية مع عنصر ربط
    private final String identifierName; // إذا كان مجرد معرف (مثل "name")
    private final Expression init; // القيمة الأولية (مثل "= expr")
    private final boolean rest; // إذا كانت 특ية انتشار (...rest)

    public BindingProperty(Token token, String propertyName, BindingElement element) {
        super(token);
        this.propertyName = propertyName;
        this.element = element;
        this.identifierName = null;
        this.init = null;
        this.rest = false;
    }

    public BindingProperty(Token token, String identifierName, Expression init) {
        super(token);
        this.propertyName = null;
        this.element = null;
        this.identifierName = identifierName;
        this.init = init;
        this.rest = false;
    }

    public BindingProperty(Token token, boolean rest, String identifierName) {
        super(token);
        this.propertyName = null;
        this.element = null;
        this.identifierName = identifierName;
        this.init = null;
        this.rest = rest;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public BindingElement getElement() {
        return element;
    }

    public String getIdentifierName() {
        return identifierName;
    }

    public Expression getInit() {
        return init;
    }

    public boolean isRest() {
        return rest;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "BindingProperty" + (propertyName != null ? " [propertyName=" + propertyName + "]" : "") + "" + (identifierName != null ? " [identifierName=" + identifierName + "]" : "") + "" + (rest ? " [rest=true]" : "") + "", "element", element, "init", init);
    }
}
