package ast;

import org.antlr.v4.runtime.Token;

/**
 * اسم خاصية في الكائن (object property name).
 * أمثلة: name, "string", 123, [expr]
 */
public class PropertyName extends AstNode {

    private final String identifierName; // معرف عادي (مثل "name")
    private final String stringValue;    // قيمة سلسلة (مثل "prop")
    private final Number numericValue;   // قيمة عددية (مثل 123)
    private final Expression computed;   // خاصية محسوبة (مثل [expr])

    /** لأنواع: name */
    public PropertyName(Token token, String identifierName) {
        super(token);
        this.identifierName = identifierName;
        this.stringValue = null;
        this.numericValue = null;
        this.computed = null;
    }

    /** لأنواع: "string" */
    public PropertyName(Token token, String stringValue, boolean isString) {
        super(token);
        this.identifierName = null;
        this.stringValue = stringValue;
        this.numericValue = null;
        this.computed = null;
    }

    /** لأنواع: 123 */
    public PropertyName(Token token, Number numericValue) {
        super(token);
        this.identifierName = null;
        this.stringValue = null;
        this.numericValue = numericValue;
        this.computed = null;
    }

    /** لأنواع: [expr] */
    public PropertyName(Token token, Expression computed) {
        super(token);
        this.identifierName = null;
        this.stringValue = null;
        this.numericValue = null;
        this.computed = computed;
    }

    public String getIdentifierName() {
        return identifierName;
    }

    public String getStringValue() {
        return stringValue;
    }

    public Number getNumericValue() {
        return numericValue;
    }

    public Expression getComputed() {
        return computed;
    }

    public boolean isIdentifier() {
        return identifierName != null;
    }

    public boolean isString() {
        return stringValue != null;
    }

    public boolean isNumeric() {
        return numericValue != null;
    }

    public boolean isComputed() {
        return computed != null;
    }

    @Override
    public String toString() {
        if (identifierName != null) return identifierName;
        if (stringValue != null) return "\"" + stringValue + "\"";
        if (numericValue != null) return numericValue.toString();
        if (computed != null) return "[" + computed + "]";
        return "";
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "PropertyName" + (identifierName != null ? " [identifierName=" + identifierName + "]" : "") + "" + (stringValue != null ? " [stringValue=" + stringValue + "]" : "") + "", "numericValue", numericValue, "computed", computed);
    }
}
