package ast;

import org.antlr.v4.runtime.Token;

/**
 * تعبير الأس: base ** exponent
 */
public class PowerExpression extends Expression {

    private final Expression base;
    private final Expression exponent;

    public PowerExpression(Token token, Expression base, Expression exponent) {
        super(token);
        this.base = base;
        this.exponent = exponent;
    }

    public Expression getBase() {
        return base;
    }

    public Expression getExponent() {
        return exponent;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "PowerExpression", "base", base, "exponent", exponent);
    }
}
