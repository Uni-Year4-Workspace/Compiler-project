package ast;

import org.antlr.v4.runtime.Token;

public class Literal extends Expression {
    private final Object value;
    private final String raw;

    public Literal(Token token, Object value, String raw) {
        super(token);
        this.value = value;
        this.raw = raw;
    }

    public Object getValue() {
        return value;
    }

    public String getRaw() {
        return raw;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "Literal" + (value != null ? " [value=" + value + "]" : "") + "");
    }
}
